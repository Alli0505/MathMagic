package com.mathmagic.domain.model

enum class Difficulty {
    EASY, HARD;

    val label get() = if (this == EASY) "Easy" else "Hard"
    val timerSeconds get() = if (this == EASY) 22 else 13
    val memoryShowSeconds get() = if (this == EASY) 2500L else 1500L
    val gridTimerSeconds get() = if (this == EASY) 35 else 22
    val blitzTimerSeconds get() = if (this == EASY) 8 else 5
    val typeItTimerSeconds get() = if (this == EASY) 22 else 14
}
