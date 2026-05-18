package com.mathmagic.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.usecase.GetHighScoresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultUiState(
    val topScores: List<HighScore> = emptyList(),
    val isNewRecord: Boolean = false,
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val getHighScores: GetHighScoresUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState())
    val state = _state.asStateFlow()

    fun load(modeId: String, difficulty: String, currentPoints: Int) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        val mode = gameModeById(modeId)
        val key = mode.highScoreKey(diff)
        viewModelScope.launch {
            val best = getHighScores.getBest(key)
            val isRecord = best != null && currentPoints >= best
            _state.update { it.copy(isNewRecord = isRecord) }
            getHighScores(key).collect { scores ->
                _state.update { it.copy(topScores = scores) }
            }
        }
    }

    private fun gameModeById(id: String): GameMode = when (id) {
        "counting" -> GameMode.Classic.Counting
        "addition" -> GameMode.Classic.AddSubtract
        "multiplication" -> GameMode.Classic.MultiplyDivide
        "fractions" -> GameMode.Classic.Fractions
        "typeit" -> GameMode.TypeIt
        "memory" -> GameMode.MemoryFlash
        "gridsum" -> GameMode.NumberGrid
        "blitz" -> GameMode.SpeedBlitz
        else -> GameMode.Classic.Counting
    }
}
