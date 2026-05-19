package com.mathmagic.presentation.game.classic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathmagic.domain.generator.QuestionGenerator
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.model.Question
import com.mathmagic.domain.usecase.GetHintUseCase
import com.mathmagic.domain.usecase.SaveHighScoreUseCase
import com.mathmagic.domain.usecase.UpdateTopicAccuracyUseCase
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

enum class AnswerState { IDLE, CORRECT, WRONG, TIMEOUT }

data class ClassicUiState(
    val question: Question? = null,
    val questionNumber: Int = 0,
    val total: Int = 10,
    val score: Int = 0,
    val points: Int = 0,
    val streak: Int = 0,
    val selectedOption: String? = null,
    val answerState: AnswerState = AnswerState.IDLE,
    val feedback: String = "",
    val timerSeconds: Int = 22,
    val timerMax: Int = 22,
    val difficulty: Difficulty = Difficulty.EASY,
    val hint: String? = null,
    val isLoadingHint: Boolean = false,
)

sealed class ClassicEvent {
    data class Finished(val modeId: String, val difficulty: String, val points: Int, val score: Int, val total: Int) : ClassicEvent()
    object ShowConfetti : ClassicEvent()
    object ShowFloatScore : ClassicEvent()
}

@HiltViewModel
class ClassicGameViewModel @Inject constructor(
    private val generator: QuestionGenerator,
    private val saveHighScore: SaveHighScoreUseCase,
    private val getHint: GetHintUseCase,
    private val updateTopicAccuracy: UpdateTopicAccuracyUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ClassicUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<ClassicEvent>()
    val events = _events.asSharedFlow()

    private var timerJob: Job? = null
    private var mode: GameMode = GameMode.Classic.Counting
    private var currentTimerValue = 22

    fun init(modeId: String, difficulty: String) {
        val diff = if (difficulty == "hard") Difficulty.HARD else Difficulty.EASY
        mode = modeById(modeId)
        _state.update { it.copy(difficulty = diff, timerMax = diff.timerSeconds, timerSeconds = diff.timerSeconds) }
        nextQuestion()
    }

    fun pickOption(option: String) {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE || s.question == null) return
        timerJob?.cancel()
        val correct = option == s.question.answer
        val newStreak = if (correct) s.streak + 1 else 0
        val timeBonus = if (correct) currentTimerValue / 2 else 0
        val pts = if (correct) 10 + timeBonus else 0
        val fb = if (correct) correctFeedback() + " (+${10 + timeBonus} pts)" else "Answer: ${s.question.answer} 😊"
        _state.update {
            it.copy(
                selectedOption = option,
                answerState = if (correct) AnswerState.CORRECT else AnswerState.WRONG,
                score = if (correct) it.score + 1 else it.score,
                points = it.points + pts,
                streak = newStreak,
                feedback = fb,
            )
        }

        // Record topic accuracy (fire and forget)
        viewModelScope.launch { updateTopicAccuracy(mode.id, correct) }

        if (correct) {
            viewModelScope.launch {
                _events.emit(ClassicEvent.ShowConfetti)
                _events.emit(ClassicEvent.ShowFloatScore)
            }
            viewModelScope.launch { delay(1500); advance() }
        } else {
            // Fetch AI hint while the wrong-answer feedback is visible
            viewModelScope.launch {
                _state.update { it.copy(isLoadingHint = true) }
                val hintText = getHint(
                    s.question.text ?: s.question.label,
                    s.question.answer,
                )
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
                delay(1000)
                currentTimerValue--
                _state.update { it.copy(timerSeconds = currentTimerValue) }
            }
            timeout()
        }
    }

    private fun timeout() {
        val s = _state.value
        if (s.answerState != AnswerState.IDLE) return
        _state.update { it.copy(answerState = AnswerState.TIMEOUT, streak = 0, feedback = "⏰ Time's up! Answer: ${s.question?.answer}") }
        viewModelScope.launch { updateTopicAccuracy(mode.id, false) }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingHint = true) }
            val hintText = getHint(
                s.question?.text ?: s.question?.label ?: "",
                s.question?.answer ?: "",
            )
            _state.update { it.copy(hint = hintText, isLoadingHint = false) }
        }
        viewModelScope.launch { delay(3500); advance() }
    }

    private fun advance() {
        val s = _state.value
        val next = s.questionNumber + 1
        if (next >= s.total) {
            finish()
            return
        }
        _state.update { it.copy(questionNumber = next, answerState = AnswerState.IDLE, selectedOption = null, feedback = "", hint = null, isLoadingHint = false) }
        nextQuestion()
    }

    private fun nextQuestion() {
        val q = generator.generate(mode, _state.value.difficulty)
        _state.update { it.copy(question = q) }
        startTimer()
    }

    private fun finish() {
        timerJob?.cancel()
        val s = _state.value
        viewModelScope.launch {
            saveHighScore(HighScore(
                key = mode.highScoreKey(s.difficulty),
                points = s.points,
                correct = s.score,
                total = s.total,
                date = SimpleDateFormat("MM/dd/yy", Locale.US).format(Date()),
            ))
            _events.emit(ClassicEvent.Finished(mode.id, s.difficulty.name.lowercase(), s.points, s.score, s.total))
        }
    }

    private fun correctFeedback() = listOf("Great! 🎉", "Awesome! 🌟", "Got it! ✨", "Well done! 🎊", "Perfect! 💫", "Brilliant! 🚀", "Yes! ⭐", "Correct! 🥳").random()

    private fun modeById(id: String) = when (id) {
        "counting" -> GameMode.Classic.Counting
        "addition" -> GameMode.Classic.AddSubtract
        "multiplication" -> GameMode.Classic.MultiplyDivide
        "fractions" -> GameMode.Classic.Fractions
        else -> GameMode.Classic.Counting
    }

    override fun onCleared() { timerJob?.cancel() }
}
