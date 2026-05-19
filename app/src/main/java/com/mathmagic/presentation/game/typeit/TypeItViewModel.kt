package com.mathmagic.presentation.game.typeit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.generator.QuestionGenerator
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.usecase.GetHintUseCase
import com.mathmagic.domain.usecase.SaveHighScoreUseCase
import com.mathmagic.domain.usecase.UpdateTopicAccuracyUseCase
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

data class TypeItUiState(
    val questionText: String = "",
    val correctAnswer: String = "",
    val questionNumber: Int = 0,
    val total: Int = 10,
    val score: Int = 0,
    val points: Int = 0,
    val streak: Int = 0,
    val inputValue: String = "",
    val answerState: AnswerState = AnswerState.IDLE,
    val feedback: String = "",
    val timerSeconds: Int = 22,
    val timerMax: Int = 22,
    val difficulty: Difficulty = Difficulty.EASY,
    val hint: String? = null,
    val isLoadingHint: Boolean = false,
)

sealed class TypeItEvent {
    data class Finished(val difficulty: String, val points: Int, val score: Int, val total: Int) : TypeItEvent()
}

@HiltViewModel
class TypeItViewModel @Inject constructor(
    private val generator: QuestionGenerator,
    private val saveHighScore: SaveHighScoreUseCase,
    private val getHint: GetHintUseCase,
    private val updateTopicAccuracy: UpdateTopicAccuracyUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TypeItUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<TypeItEvent>()
    val events = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var currentTimerValue = 22

    fun init(difficulty: String) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        _state.update { it.copy(difficulty = diff, timerMax = diff.typeItTimerSeconds, timerSeconds = diff.typeItTimerSeconds) }
        nextQuestion()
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
        val correct = s.inputValue.trim() == s.correctAnswer.trim()
        val newStreak = if (correct) s.streak + 1 else 0
        val timeBonus = if (correct) currentTimerValue / 2 else 0
        val pts = if (correct) 12 + timeBonus else 0
        val fb = if (correct) correctFeedback() + " (+${12 + timeBonus} pts)" else "Answer was ${s.correctAnswer} 😊"
        _state.update {
            it.copy(
                answerState = if (correct) AnswerState.CORRECT else AnswerState.WRONG,
                score = if (correct) it.score + 1 else it.score,
                points = it.points + pts,
                streak = newStreak,
                feedback = fb,
            )
        }

        viewModelScope.launch { updateTopicAccuracy("typeit", correct) }

        if (correct) {
            viewModelScope.launch { delay(1600); advance() }
        } else {
            viewModelScope.launch {
                _state.update { it.copy(isLoadingHint = true) }
                val hintText = getHint(s.questionText, s.correctAnswer)
                _state.update { it.copy(hint = hintText, isLoadingHint = false) }
            }
            viewModelScope.launch { delay(3500); advance() }
        }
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
        _state.update { it.copy(answerState = AnswerState.TIMEOUT, streak = 0, feedback = "⏰ Time's up! Answer: ${s.correctAnswer}") }
        viewModelScope.launch { updateTopicAccuracy("typeit", false) }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingHint = true) }
            val hintText = getHint(s.questionText, s.correctAnswer)
            _state.update { it.copy(hint = hintText, isLoadingHint = false) }
        }
        viewModelScope.launch { delay(3500); advance() }
    }

    private fun advance() {
        val s = _state.value
        val next = s.questionNumber + 1
        if (next >= s.total) { finish(); return }
        _state.update { it.copy(questionNumber = next, answerState = AnswerState.IDLE, inputValue = "", feedback = "", hint = null, isLoadingHint = false) }
        nextQuestion()
    }

    private fun nextQuestion() {
        val tq = generator.generateTextQuestion(_state.value.difficulty)
        _state.update { it.copy(questionText = tq.questionText, correctAnswer = tq.answer.toString()) }
        startTimer()
    }

    private fun finish() {
        val s = _state.value
        viewModelScope.launch {
            saveHighScore(HighScore(
                key = GameMode.TypeIt.highScoreKey(s.difficulty),
                points = s.points, correct = s.score, total = s.total,
                date = SimpleDateFormat("MM/dd/yy", Locale.US).format(Date()),
            ))
            _events.emit(TypeItEvent.Finished(s.difficulty.name.lowercase(), s.points, s.score, s.total))
        }
    }

    private fun correctFeedback() = listOf("Great! 🎉", "Awesome! 🌟", "Got it! ✨", "Well done! 🎊", "Perfect! 💫").random()

    override fun onCleared() { timerJob?.cancel() }
}
