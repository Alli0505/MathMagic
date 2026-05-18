package com.mathmagic.presentation.game.blitz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.generator.QuestionGenerator
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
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

private const val BLITZ_TOTAL = 20

data class BlitzUiState(
    val questions: List<Pair<String, Int>> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val points: Int = 0,
    val inputValue: String = "",
    val answerState: AnswerState = AnswerState.IDLE,
    val timerSeconds: Int = 8,
    val timerMax: Int = 8,
    val difficulty: Difficulty = Difficulty.EASY,
    val total: Int = BLITZ_TOTAL,
)

sealed class BlitzEvent {
    data class Finished(val difficulty: String, val points: Int, val score: Int, val total: Int) : BlitzEvent()
}

@HiltViewModel
class SpeedBlitzViewModel @Inject constructor(
    private val generator: QuestionGenerator,
    private val saveHighScore: SaveHighScoreUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BlitzUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<BlitzEvent>()
    val events = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var currentTimerValue = 8

    fun init(difficulty: String) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        val qs = (0 until BLITZ_TOTAL).map {
            val tq = generator.generateTextQuestion(diff)
            tq.questionText to tq.answer
        }
        _state.update { it.copy(difficulty = diff, questions = qs, currentIndex = 0, score = 0, points = 0, timerMax = diff.blitzTimerSeconds) }
        startTimer()
    }

    fun appendKey(key: String) {
        if (_state.value.answerState != AnswerState.IDLE) return
        if (_state.value.inputValue.length >= 6) return
        _state.update { it.copy(inputValue = it.inputValue + key) }
    }

    fun deleteKey() {
        if (_state.value.answerState != AnswerState.IDLE) return
        _state.update { it.copy(inputValue = it.inputValue.dropLast(1)) }
    }

    fun submit() {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE || s.inputValue.isEmpty()) return
        timerJob?.cancel()
        val q = s.questions[s.currentIndex]
        val correct = s.inputValue.trim() == q.second.toString()
        val timeBonus = if (correct) currentTimerValue * 2 / 3 else 0
        val pts = if (correct) 8 + timeBonus else 0
        _state.update {
            it.copy(
                answerState = if (correct) AnswerState.CORRECT else AnswerState.WRONG,
                score = if (correct) it.score + 1 else it.score,
                points = it.points + pts,
            )
        }
        viewModelScope.launch { delay(900); advance() }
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
            advance()
        }
    }

    private fun advance() {
        val s = _state.value
        val next = s.currentIndex + 1
        if (next >= s.total) { finish(); return }
        _state.update { it.copy(currentIndex = next, answerState = AnswerState.IDLE, inputValue = "") }
        startTimer()
    }

    private fun finish() {
        val s = _state.value
        viewModelScope.launch {
            saveHighScore(HighScore(
                key = GameMode.SpeedBlitz.highScoreKey(s.difficulty),
                points = s.points, correct = s.score, total = s.total,
                date = SimpleDateFormat("MM/dd/yy", Locale.US).format(Date()),
            ))
            _events.emit(BlitzEvent.Finished(s.difficulty.name.lowercase(), s.points, s.score, s.total))
        }
    }

    override fun onCleared() { timerJob?.cancel() }
}
