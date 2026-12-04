package com.Fawwose5.Hovwep.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.data.sample.SampleData
import com.Fawwose5.Hovwep.domain.model.Bench
import com.Fawwose5.Hovwep.domain.model.BenchCell
import com.Fawwose5.Hovwep.domain.model.Commission
import com.Fawwose5.Hovwep.domain.model.Cut
import com.Fawwose5.Hovwep.domain.model.LevelConfig
import com.Fawwose5.Hovwep.domain.model.RoomBonuses
import com.Fawwose5.Hovwep.domain.model.RoundOutcome
import com.Fawwose5.Hovwep.domain.model.RoundSummary
import com.Fawwose5.Hovwep.domain.model.TapOutcome
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import com.Fawwose5.Hovwep.domain.repository.SettingsRepository
import com.Fawwose5.Hovwep.domain.usecase.GenerateBenchUseCase
import com.Fawwose5.Hovwep.domain.usecase.RenovateRoomUseCase
import com.Fawwose5.Hovwep.domain.usecase.ResolveTapUseCase
import com.Fawwose5.Hovwep.domain.usecase.ScoreRoundUseCase
import com.Fawwose5.Hovwep.domain.usecase.ValidateBenchUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateBench: GenerateBenchUseCase,
    private val validateBench: ValidateBenchUseCase,
    private val resolveTap: ResolveTapUseCase,
    private val scoreRound: ScoreRoundUseCase,
    private val renovateRoom: RenovateRoomUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val roundEnded = Channel<RoundSummary>(Channel.BUFFERED)
    val events: Flow<RoundSummary> = roundEnded.receiveAsFlow()

    private var bench: Bench? = null
    private var chainCut: Cut? = null
    private var chainThreshold = GameConfig.CHAIN_X2
    private var attempt = 0
    private var loupeJob: Job? = null
    private var flawJob: Job? = null
    private var closingJob: Job? = null
    private var closed = false

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { value ->
                _state.update { it.copy(settings = value) }
            }
        }
    }

    fun start(level: Int) {
        closed = false
        attempt += 1
        chainCut = null
        loupeJob?.cancel()
        flawJob?.cancel()
        closingJob?.cancel()
        _state.update { it.copy(loading = true, level = level, paused = false) }

        viewModelScope.launch {
            val config = SampleData.levelOf(level)
            val bonuses = renovateRoom.bonusesOf(
                progressRepository.progress.value,
                SampleData.clubRooms
            )
            chainThreshold = bonuses.chainThreshold
            val prepared = buildBench(config, bonuses)
            bench = prepared
            _state.update {
                it.copy(
                    loading = false,
                    level = level,
                    cells = prepared.cells,
                    commissions = prepared.commissions,
                    moves = prepared.moves,
                    flaws = 0,
                    craft = 0,
                    chain = 1,
                    chainMultiplier = 1,
                    bestChain = 1,
                    loupes = prepared.loupes,
                    loupeActive = false,
                    hintCell = -1,
                    hintUsed = false,
                    flawCell = -1,
                    paused = false,
                    pauseDialog = false,
                    settings = settingsRepository.settings.value
                )
            }
        }
    }

    fun tap(index: Int) {
        val current = bench ?: return
        val snapshot = _state.value
        if (snapshot.loading || snapshot.paused || closed) return

        when (val outcome = resolveTap(current, index, snapshot.chain, chainCut, chainThreshold)) {
            is TapOutcome.Blocked -> {
                bench = outcome.bench
                _state.update { it.copy(cells = outcome.bench.cells) }
            }

            is TapOutcome.Flaw -> {
                bench = outcome.bench
                chainCut = null
                val flaws = snapshot.flaws + 1
                _state.update {
                    it.copy(
                        cells = outcome.bench.cells,
                        moves = outcome.bench.moves,
                        flaws = flaws,
                        chain = 1,
                        chainMultiplier = 1,
                        flawCell = outcome.index,
                        hintCell = -1
                    )
                }
                markFlawCleared()
                when {
                    flaws >= GameConfig.FLAW_LIMIT -> finish(RoundOutcome.TOO_MANY_FLAWS)
                    outcome.bench.moves <= 0 -> finish(RoundOutcome.OUT_OF_MOVES)
                }
            }

            is TapOutcome.Placed -> {
                bench = outcome.bench
                chainCut = outcome.cut
                val craft = snapshot.craft + outcome.gained
                val bestChain = maxOf(snapshot.bestChain, outcome.multiplier)
                _state.update {
                    it.copy(
                        cells = outcome.bench.cells,
                        commissions = outcome.bench.commissions,
                        moves = outcome.bench.moves,
                        loupes = outcome.bench.loupes,
                        craft = craft,
                        chain = outcome.chain,
                        chainMultiplier = outcome.multiplier,
                        bestChain = bestChain,
                        hintCell = -1,
                        flawCell = -1
                    )
                }
                when {
                    outcome.bench.commissions.all { it.isComplete } -> finish(RoundOutcome.WIN)
                    outcome.bench.moves <= 0 -> finish(RoundOutcome.OUT_OF_MOVES)
                }
            }
        }
    }

    fun useLoupe() {
        val snapshot = _state.value
        if (snapshot.loupes <= 0 || snapshot.loupeActive || snapshot.paused || closed) return
        _state.update { it.copy(loupes = it.loupes - 1, loupeActive = true) }
        bench = bench?.copy(loupes = _state.value.loupes)
        loupeJob?.cancel()
        loupeJob = viewModelScope.launch {
            delay(GameConfig.LOUPE_WINDOW_MS)
            _state.update { it.copy(loupeActive = false) }
        }
    }

    fun useHint() {
        val snapshot = _state.value
        if (snapshot.hintUsed || snapshot.paused || closed) return
        val target = snapshot.cells.indexOfFirst { cell ->
            cell.isTappable && snapshot.commissions.any { !it.isComplete && it.stone == cell.stone }
        }
        if (target < 0) return
        _state.update { it.copy(hintCell = target, hintUsed = true) }
    }

    fun pause() {
        loupeJob?.cancel()
        flawJob?.cancel()
        if (closed) return
        _state.update { it.copy(paused = true, loupeActive = false) }
    }

    fun openPause() {
        pause()
        _state.update { it.copy(pauseDialog = true) }
    }

    fun resume() {
        _state.update { it.copy(paused = false, pauseDialog = false) }
    }

    override fun onCleared() {
        loupeJob?.cancel()
        flawJob?.cancel()
        closingJob?.cancel()
        super.onCleared()
    }

    private fun markFlawCleared() {
        flawJob?.cancel()
        flawJob = viewModelScope.launch {
            delay(280)
            _state.update { it.copy(flawCell = -1) }
        }
    }

    private fun finish(outcome: RoundOutcome) {
        if (closed) return
        closed = true
        loupeJob?.cancel()
        val snapshot = _state.value
        val active = bench ?: return
        val summary = scoreRound(
            level = snapshot.level,
            outcome = outcome,
            craft = snapshot.craft,
            bestChain = snapshot.bestChain,
            movesLeft = snapshot.moves.coerceAtLeast(0),
            seed = active.seed,
            slots = active.commissions
        )
        progressRepository.recordRound(summary)
        closingJob?.cancel()
        closingJob = viewModelScope.launch {
            delay(if (snapshot.settings.reducedMotion) 140L else 460L)
            roundEnded.send(summary)
        }
    }

    private fun buildBench(config: LevelConfig, bonuses: RoomBonuses): Bench {
        var candidate = generateBench(config, attempt, bonuses)
        var tries = 0
        while (!validateBench(candidate) && tries < GameConfig.MAX_GENERATION_TRIES) {
            tries += 1
            candidate = generateBench(config, attempt + tries * 31, bonuses)
        }
        if (validateBench(candidate)) return candidate
        return fallbackBench(config, bonuses)
    }

    private fun fallbackBench(config: LevelConfig, bonuses: RoomBonuses): Bench {
        val demand = (config.demandPerTray - bonuses.demandReduction).coerceAtLeast(2)
        val cells = SampleData.fallbackBench.mapIndexed { index, stone ->
            BenchCell(id = index, stone = stone)
        }
        val queue = SampleData.fallbackBench
        return Bench(
            cells = cells,
            queue = queue,
            commissions = config.demands.map { Commission(stone = it, demand = demand) },
            moves = config.moveBudget + bonuses.extraMoves,
            loupes = (1 + bonuses.extraLoupes).coerceAtMost(GameConfig.LOUPE_MAX),
            seed = config.level,
            nextId = cells.size
        )
    }
}
