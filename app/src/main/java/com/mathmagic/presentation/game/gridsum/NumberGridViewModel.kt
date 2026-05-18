package com.mathmagic.presentation.game.gridsum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.GridCell
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.usecase.SaveHighScoreUseCase
import com.mathmagic.presentation.game.classic.AnswerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.random.Random

data class GridUiState(
    val cells: List<GridCell> = emptyList(),
    val target: Int = 0,
    val columns: Int = 3,
    val questionNumber: Int = 0,
    val total: Int = 10,
    val score: Int = 0,
    val points: Int = 0,
    val streak: Int = 0,
    val answerState: AnswerState = AnswerState.IDLE,
    val feedback: String = "",
    val timerSeconds: Int = 35,
    val timerMax: Int = 35,
    val difficulty: Difficulty = Difficulty.EASY,
    val showResult: Boolean = false,
)

sealed class GridEvent {
    data class Finished(val difficulty: String, val points: Int, val score: Int, val total: Int) : GridEvent()
}

@HiltViewModel
class NumberGridViewModel @Inject constructor(
    private val saveHighScore: SaveHighScoreUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(GridUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<GridEvent>()
    val events = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var currentTimerValue = 35

    fun init(difficulty: String) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        _state.update { it.copy(difficulty = diff, timerMax = diff.gridTimerSeconds) }
        buildGrid(diff)
    }

    fun toggleCell(index: Int) {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE) return
        val updatedCells = s.cells.mapIndexed { i, cell ->
            if (i == index) cell.copy(isSelected = !cell.isSelected) else cell
        }
        _state.update { it.copy(cells = updatedCells) }
    }

    fun clearSelection() {
        _state.update { it.copy(cells = it.cells.map { cell -> cell.copy(isSelected = false) }) }
    }

    fun submit() {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE) return
        timerJob?.cancel()
        val selectedSum = s.cells.filter { it.isSelected }.sumOf { it.value }
        val correct = selectedSum == s.target
        val fb = when {
            correct -> "Perfect! (+15 pts)"
            s.cells.none { it.isSelected } -> "Pick some numbers first!"
            else -> "Sum was $selectedSum, needed ${s.target} 😊"
        }
        _state.update {
            it.copy(
                answerState = if (correct) AnswerState.CORRECT else AnswerState.WRONG,
                score = if (correct) it.score + 1 else it.score,
                points = if (correct) it.points + 15 else it.points,
                streak = if (correct) it.streak + 1 else 0,
                feedback = fb,
                showResult = true,
            )
        }
        viewModelScope.launch { delay(1800); advance() }
    }

    private fun startTimer() {
        timerJob?.cancel()
        val max = _state.value.timerMax
        currentTimerValue = max
        _state.update { it.copy(timerSeconds = max) }
        timerJob = viewModelScope.launch {
            while (currentTimerValue > 0) {
                delay(1000); currentTimerValue--
                _state.update { it.copy(timerSeconds = currentTimerValue) }
            }
            timeout()
        }
    }

    private fun timeout() {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE) return
        _state.update { it.copy(answerState = AnswerState.TIMEOUT, streak = 0, feedback = "⏰ Time's up!", showResult = true) }
        viewModelScope.launch { delay(1800); advance() }
    }

    private fun advance() {
        val s = _state.value
        val next = s.questionNumber + 1
        if (next >= s.total) { finish(); return }
        _state.update { it.copy(questionNumber = next, answerState = AnswerState.IDLE, feedback = "", showResult = false) }
        buildGrid(s.difficulty)
    }

    private fun buildGrid(difficulty: Difficulty) {
        val lo = if (difficulty == Difficulty.EASY) 1 else 2
        val hi = if (difficulty == Difficulty.EASY) 9 else 15
        val size = if (difficulty == Difficulty.EASY) 9 else 12
        val nums = (0 until size).map { Random.nextInt(lo, hi + 1) }
        val solCount = Random.nextInt(2, 5)
        val solIndices = nums.indices.toList().shuffled().take(solCount)
        val target = solIndices.sumOf { nums[it] }
        val cells = nums.mapIndexed { i, v -> GridCell(index = i, value = v, isSolution = i in solIndices) }
        _state.update { it.copy(cells = cells, target = target, columns = 3) }
        startTimer()
    }

    private fun finish() {
        val s = _state.value
        viewModelScope.launch {
            saveHighScore(HighScore(
                key = GameMode.NumberGrid.highScoreKey(s.difficulty),
                points = s.points, correct = s.score, total = s.total,
                date = SimpleDateFormat("MM/dd/yy", Locale.US).format(Date()),
            ))
            _events.emit(GridEvent.Finished(s.difficulty.name.lowercase(), s.points, s.score, s.total))
        }
    }

    override fun onCleared() { timerJob?.cancel() }
}
