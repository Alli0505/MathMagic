package com.mathmagic.presentation.game.memory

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

enum class FlashPhase { SHOW, INPUT }

data class MemoryUiState(
    val questionText: String = "",
    val correctAnswer: String = "",
    val phase: FlashPhase = FlashPhase.SHOW,
    val showCountdown: Float = 2.5f,
    val questionNumber: Int = 0,
    val total: Int = 10,
    val score: Int = 0,
    val points: Int = 0,
    val streak: Int = 0,
    val inputValue: String = "",
    val answerState: AnswerState = AnswerState.IDLE,
    val feedback: String = "",
    val timerSeconds: Int = 18,
    val timerMax: Int = 18,
    val difficulty: Difficulty = Difficulty.EASY,
)

sealed class MemoryEvent {
    data class Finished(val difficulty: String, val points: Int, val score: Int, val total: Int) : MemoryEvent()
}

@HiltViewModel
class MemoryFlashViewModel @Inject constructor(
    private val generator: QuestionGenerator,
    private val saveHighScore: SaveHighScoreUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MemoryUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<MemoryEvent>()
    val events = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var flashJob: Job? = null
    private var currentTimerValue = 18

    fun init(difficulty: String) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        val inputTimer = if (diff == Difficulty.EASY) 18 else 12
        _state.update { it.copy(difficulty = diff, timerMax = inputTimer, timerSeconds = inputTimer) }
        nextQuestion()
    }

    fun appendKey(key: String) {
        if (_state.value.answerState != AnswerState.IDLE || _state.value.phase != FlashPhase.INPUT) return
        if (_state.value.inputValue.length >= 6) return
        _state.update { it.copy(inputValue = it.inputValue + key) }
    }

    fun deleteKey() {
        if (_state.value.answerState != AnswerState.IDLE || _state.value.phase != FlashPhase.INPUT) return
        _state.update { it.copy(inputValue = it.inputValue.dropLast(1)) }
    }

    fun submit() {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE || s.inputValue.isEmpty() || s.phase != FlashPhase.INPUT) return
        timerJob?.cancel()
        val correct = s.inputValue.trim() == s.correctAnswer.trim()
        val newStreak = if (correct) s.streak + 1 else 0
        val timeBonus = if (correct) currentTimerValue / 2 else 0
        val pts = if (correct) 15 + timeBonus else 0
        val fb = if (correct) correctFeedback() + " (+${15 + timeBonus} pts)" else "Answer was ${s.correctAnswer} 😊"
        _state.update {
            it.copy(
                answerState = if (correct) AnswerState.CORRECT else AnswerState.WRONG,
                score = if (correct) it.score + 1 else it.score,
                points = it.points + pts,
                streak = newStreak,
                feedback = fb,
            )
        }
        viewModelScope.launch { delay(1600); advance() }
    }

    private fun startFlashCountdown() {
        flashJob?.cancel()
        val showMs = _state.value.difficulty.memoryShowSeconds
        val steps = (showMs / 500).toInt()
        var cnt = showMs / 1000f
        _state.update { it.copy(showCountdown = cnt, phase = FlashPhase.SHOW) }
        flashJob = viewModelScope.launch {
            repeat(steps) {
                delay(500); cnt -= 0.5f
                _state.update { it.copy(showCountdown = maxOf(0f, cnt)) }
            }
            _state.update { it.copy(phase = FlashPhase.INPUT, inputValue = "") }
            startInputTimer()
        }
    }

    private fun startInputTimer() {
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
        _state.update { it.copy(answerState = AnswerState.TIMEOUT, streak = 0, feedback = "⏰ Time's up! Answer: ${s.correctAnswer}") }
        viewModelScope.launch { delay(1600); advance() }
    }

    private fun advance() {
        val s = _state.value
        val next = s.questionNumber + 1
        if (next >= s.total) { finish(); return }
        _state.update { it.copy(questionNumber = next, answerState = AnswerState.IDLE, inputValue = "", feedback = "", phase = FlashPhase.SHOW) }
        nextQuestion()
    }

    private fun nextQuestion() {
        val tq = generator.generateTextQuestion(_state.value.difficulty)
        _state.update { it.copy(questionText = tq.questionText, correctAnswer = tq.answer.toString()) }
        startFlashCountdown()
    }

    private fun finish() {
        val s = _state.value
        viewModelScope.launch {
            saveHighScore(HighScore(
                key = GameMode.MemoryFlash.highScoreKey(s.difficulty),
                points = s.points, correct = s.score, total = s.total,
                date = SimpleDateFormat("MM/dd/yy", Locale.US).format(Date()),
            ))
            _events.emit(MemoryEvent.Finished(s.difficulty.name.lowercase(), s.points, s.score, s.total))
        }
    }

    private fun correctFeedback() = listOf("Great! 🎉", "Awesome! 🌟", "Got it! ✨", "Perfect! 💫", "Memory Master! 🧠").random()

    override fun onCleared() { timerJob?.cancel(); flashJob?.cancel() }
}
