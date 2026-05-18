package com.mathmagic.domain.model

sealed class GameMode {
    sealed class Classic : GameMode() {
        object Counting : Classic()
        object AddSubtract : Classic()
        object MultiplyDivide : Classic()
        object Fractions : Classic()
    }
    object TypeIt : GameMode()
    object MemoryFlash : GameMode()
    object NumberGrid : GameMode()
    object SpeedBlitz : GameMode()

    val id: String get() = when (this) {
        is Classic.Counting -> "counting"
        is Classic.AddSubtract -> "addition"
        is Classic.MultiplyDivide -> "multiplication"
        is Classic.Fractions -> "fractions"
        is TypeIt -> "typeit"
        is MemoryFlash -> "memory"
        is NumberGrid -> "gridsum"
        is SpeedBlitz -> "blitz"
    }

    val label: String get() = when (this) {
        is Classic.Counting -> "Counting"
        is Classic.AddSubtract -> "Add & Subtract"
        is Classic.MultiplyDivide -> "Multiply & Divide"
        is Classic.Fractions -> "Fractions"
        is TypeIt -> "Type It!"
        is MemoryFlash -> "Memory Flash"
        is NumberGrid -> "Number Grid"
        is SpeedBlitz -> "Speed Blitz"
    }

    val icon: String get() = when (this) {
        is Classic.Counting -> "🔢"
        is Classic.AddSubtract -> "➕"
        is Classic.MultiplyDivide -> "✖"
        is Classic.Fractions -> "🍕"
        is TypeIt -> "⌨️"
        is MemoryFlash -> "⚡"
        is NumberGrid -> "🔲"
        is SpeedBlitz -> "⚡🔥"
    }

    val description: String get() = when (this) {
        is Classic.Counting -> "Count objects & more"
        is Classic.AddSubtract -> "Add, subtract & missing numbers"
        is Classic.MultiplyDivide -> "Times tables & division"
        is Classic.Fractions -> "Fractions & comparisons"
        is TypeIt -> "No hints — type your answer"
        is MemoryFlash -> "Equation vanishes — remember it!"
        is NumberGrid -> "Tap cells that add up to the target"
        is SpeedBlitz -> "20 questions · fast pace · GO!"
    }

    val tag: String get() = when (this) {
        is TypeIt -> "Numpad Input"
        is MemoryFlash -> "Test Your Memory"
        is NumberGrid -> "Tap to Sum"
        is SpeedBlitz -> "Speed Challenge"
        else -> ""
    }

    fun highScoreKey(difficulty: Difficulty) = "${id}_${difficulty.name.lowercase()}"
}
