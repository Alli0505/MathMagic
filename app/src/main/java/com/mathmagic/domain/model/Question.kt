package com.mathmagic.domain.model

data class Question(
    val label: String,
    val text: String? = null,
    val visualEmojis: String? = null,
    val fraction: Fraction? = null,
    val sequence: List<Int>? = null,
    val options: List<String> = emptyList(),
    val answer: String,
) {
    data class Fraction(val numerator: Int, val denominator: Int)
}
