package com.Fawwose5.Hovwep.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Fawwose5.Hovwep.core.config.GameConfig

class AppPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences("jewel_club_atelier", Context.MODE_PRIVATE)

    fun bestCraft(): Int = store.getInt(KEY_BEST_CRAFT, 0)

    fun saveBestCraft(value: Int) {
        store.edit().putInt(KEY_BEST_CRAFT, value).apply()
    }

    fun highestLevel(): Int = store.getInt(KEY_HIGHEST_LEVEL, 1)

    fun saveHighestLevel(value: Int) {
        store.edit().putInt(KEY_HIGHEST_LEVEL, value).apply()
    }

    fun stars(): List<Int> = readInts(KEY_STARS, GameConfig.LEVEL_COUNT)

    fun saveStars(values: List<Int>) {
        store.edit().putString(KEY_STARS, values.joinToString(SEPARATOR)).apply()
    }

    fun renovationPoints(): Int = store.getInt(KEY_RENOVATION, 0)

    fun saveRenovationPoints(value: Int) {
        store.edit().putInt(KEY_RENOVATION, value).apply()
    }

    fun roomStages(): List<Int> = readInts(KEY_ROOMS, GameConfig.ROOM_COUNT)

    fun saveRoomStages(values: List<Int>) {
        store.edit().putString(KEY_ROOMS, values.joinToString(SEPARATOR)).apply()
    }

    fun cutLabels(): Boolean = store.getBoolean(KEY_CUT_LABELS, false)

    fun highlightMatches(): Boolean = store.getBoolean(KEY_HIGHLIGHT, true)

    fun reducedMotion(): Boolean = store.getBoolean(KEY_MOTION, false)

    fun saveSettings(cutLabels: Boolean, highlight: Boolean, reducedMotion: Boolean) {
        store.edit()
            .putBoolean(KEY_CUT_LABELS, cutLabels)
            .putBoolean(KEY_HIGHLIGHT, highlight)
            .putBoolean(KEY_MOTION, reducedMotion)
            .apply()
    }

    private fun readInts(key: String, size: Int): List<Int> {
        val raw = store.getString(key, null)
        val parsed = raw?.split(SEPARATOR)?.mapNotNull { it.toIntOrNull() }.orEmpty()
        return List(size) { parsed.getOrElse(it) { 0 } }
    }

    private companion object {
        const val SEPARATOR = ","
        const val KEY_BEST_CRAFT = "best_craft"
        const val KEY_HIGHEST_LEVEL = "highest_level"
        const val KEY_STARS = "stars"
        const val KEY_RENOVATION = "renovation_points"
        const val KEY_ROOMS = "room_stages"
        const val KEY_CUT_LABELS = "cut_labels"
        const val KEY_HIGHLIGHT = "highlight_matches"
        const val KEY_MOTION = "reduced_motion"
    }
}
