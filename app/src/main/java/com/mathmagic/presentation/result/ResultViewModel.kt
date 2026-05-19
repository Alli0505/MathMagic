package com.mathmagic.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.usecase.GetCoachFeedbackUseCase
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
    val coachMessage: String? = null,
    val isLoadingCoach: Boolean = false,
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val getHighScores: GetHighScoresUseCase,
    private val getCoachFeedback: GetCoachFeedbackUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState())
    val state = _state.asStateFlow()

    fun load(modeId: String, difficulty: String, currentPoints: Int, score: Int, total: Int) {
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
        viewModelScope.launch {
            _state.update { it.copy(isLoadingCoach = true) }
            val message = getCoachFeedback(modeId, difficulty, score, total, currentPoints)
            _state.update { it.copy(coachMessage = message, isLoadingCoach = false) }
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
