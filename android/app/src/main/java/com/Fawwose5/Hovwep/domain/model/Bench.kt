package com.Fawwose5.Hovwep.domain.model

data class Bench(
    val cells: List<BenchCell>,
    val queue: List<Stone>,
    val commissions: List<Commission>,
    val moves: Int,
    val loupes: Int,
    val seed: Int,
    val nextId: Int
)
