package com.Fawwose5.Hovwep.domain.model

data class BenchCell(
    val id: Int,
    val stone: Stone,
    val isSealed: Boolean = false,
    val isRare: Boolean = false,
    val crackedFor: Int = 0
) {
    val isTappable: Boolean get() = !isSealed && crackedFor == 0
}
