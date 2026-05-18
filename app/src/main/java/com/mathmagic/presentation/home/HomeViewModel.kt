package com.mathmagic.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.usecase.GetHighScoresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val difficulty: Difficulty = Difficulty.EASY,
    val bestScores: Map<String, Int> = emptyMap(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHighScores: GetHighScoresUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    private val allModes: List<GameMode> = listOf(
        GameMode.Classic.Counting, GameMode.Classic.AddSubtract,
        GameMode.Classic.MultiplyDivide, GameMode.Classic.Fractions,
        GameMode.TypeIt, GameMode.MemoryFlash, GameMode.NumberGrid, GameMode.SpeedBlitz,
    )

    init {
        loadBestScores()
    }

    fun setDifficulty(difficulty: Difficulty) {
        _state.update { it.copy(difficulty = difficulty) }
        loadBestScores()
    }

    private fun loadBestScores() {
        viewModelScope.launch {
            val scores = mutableMapOf<String, Int>()
            allModes.forEach { mode ->
                Difficulty.entries.forEach { diff ->
                    val key = mode.highScoreKey(diff)
                    val best = getHighScores.getBest(key)
                    if (best != null) scores[key] = best
                }
            }
            _state.update { it.copy(bestScores = scores) }
        }
    }
}
