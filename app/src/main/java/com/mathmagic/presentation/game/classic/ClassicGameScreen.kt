package com.mathmagic.presentation.game.classic

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.Question
import com.mathmagic.presentation.components.*
import com.mathmagic.presentation.theme.*

private val classicColor = mapOf(
    "counting" to CardCounting,
    "addition" to CardAddSub,
    "multiplication" to CardMult,
    "fractions" to CardFraction,
)

@Composable
fun ClassicGameScreen(
    modeId: String,
    difficulty: String,
    onFinish: (String, String, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    viewModel: ClassicGameViewModel = hiltViewModel(),
) {
    LaunchedEffect(modeId, difficulty) { viewModel.init(modeId, difficulty) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is ClassicEvent.Finished) onFinish(event.modeId, event.difficulty, event.points, event.score, event.total)
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val color = classicColor[modeId] ?: Purple400

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BackButton(onClick = onBack)
                ProgressBar(progress = state.questionNumber.toFloat() / state.total, color = color, modifier = Modifier.weight(1f))
                Text(text = "⭐ ${state.score}/${state.questionNumber}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Timer row
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TimerRing(timeLeft = state.timerSeconds, timeMax = state.timerMax)
                DifficultyChip(difficulty = state.difficulty)
                if (state.streak >= 3) StreakChip(streak = state.streak)
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "Pts: ${state.points}", fontSize = 12.sp, color = Color.White.copy(0.5f), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Question card
            val qBorderColor = when (state.answerState) {
                AnswerState.CORRECT -> Green400
                AnswerState.WRONG, AnswerState.TIMEOUT -> Red400
                AnswerState.IDLE -> SurfaceAlpha17
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = qBorderColor) {
                Text(text = "Q ${state.questionNumber + 1}/${state.total}", fontSize = 11.sp, color = Color.White.copy(0.38f), modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(4.dp))
                state.question?.let { q ->
                    Text(text = q.label, fontSize = 14.sp, color = Color.White.copy(0.78f), modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(modifier = Modifier.height(10.dp))
                    QuestionVisual(question = q)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Options grid
            state.question?.let { q ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.take(2).forEach { opt -> OptionButton(opt = opt, q = q, state = state, onClick = { viewModel.pickOption(opt) }, modifier = Modifier.weight(1f)) }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.drop(2).forEach { opt -> OptionButton(opt = opt, q = q, state = state, onClick = { viewModel.pickOption(opt) }, modifier = Modifier.weight(1f)) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Feedback
            if (state.feedback.isNotEmpty()) {
                Text(
                    text = state.feedback,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.answerState == AnswerState.CORRECT) Green400 else Red400,
                    textAlign = TextAlign.Center,
                )
            }

            // AI Hint (shown after wrong answer / timeout)
            if (state.answerState == AnswerState.WRONG || state.answerState == AnswerState.TIMEOUT) {
                Spacer(modifier = Modifier.height(6.dp))
                HintCard(hint = state.hint, isLoading = state.isLoadingHint)
            }
        }
    }
}

@Composable
private fun OptionButton(opt: String, q: Question, state: ClassicUiState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isCorrect = opt == q.answer
    val isSelected = opt == state.selectedOption
    val (bg, border) = when {
        state.answerState != AnswerState.IDLE && isCorrect -> Green400.copy(0.22f) to Green400
        state.answerState != AnswerState.IDLE && isSelected -> Red400.copy(0.18f) to Red400
        else -> SurfaceAlpha08 to SurfaceAlpha17
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(18.dp))
            .then(if (state.answerState == AnswerState.IDLE) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 17.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = opt, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
    }
}

@Composable
private fun QuestionVisual(question: Question) {
    when {
        question.visualEmojis != null -> Text(
            text = question.visualEmojis,
            fontSize = 24.sp,
            lineHeight = 40.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            letterSpacing = 3.sp,
        )
        question.fraction != null -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FractionPie(numerator = question.fraction.numerator, denominator = question.fraction.denominator)
        }
        question.sequence != null -> Text(
            text = question.sequence.joinToString("  ·  ") + "  ·  ❓",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        question.text != null -> Text(
            text = question.text,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(Color.White.copy(0.10f))
            .border(1.dp, Color.White.copy(0.18f), RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    ) {
        Text(text = "← Home", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
