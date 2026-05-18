package com.mathmagic.domain.model

data class GridCell(
    val index: Int,
    val value: Int,
    val isSelected: Boolean = false,
    val isSolution: Boolean = false,
)
