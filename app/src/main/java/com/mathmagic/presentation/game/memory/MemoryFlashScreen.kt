package com.mathmagic.presentation.game.memory

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathmagic.presentation.components.*
import com.mathmagic.presentation.game.classic.AnswerState
import com.mathmagic.presentation.game.typeit.NumpadPanel
import com.mathmagic.presentation.theme.*

@Composable
fun MemoryFlashScreen(
    difficulty: String,
    onFinish: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    viewModel: MemoryFlashViewModel = hiltViewModel(),
) {
    LaunchedEffect(difficulty) { viewModel.init(difficulty) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is MemoryEvent.Finished) onFinish(event.difficulty, event.points, event.score, event.total)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BackButton(onBack)
                ProgressBar(progress = state.questionNumber.toFloat() / state.total, color = Cyan500, modifier = Modifier.weight(1f))
                Text(text = "⭐ ${state.score}/${state.questionNumber}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TimerRing(timeLeft = state.timerSeconds, timeMax = state.timerMax)
                DifficultyChip(state.difficulty)
                if (state.streak >= 3) StreakChip(state.streak)
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "Pts: ${state.points}", fontSize = 12.sp, color = Color.White.copy(0.5f), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Flash card
            val borderColor = when (state.answerState) {
                AnswerState.CORRECT -> Green400; AnswerState.WRONG, AnswerState.TIMEOUT -> Red400; else -> SurfaceAlpha17
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = borderColor) {
                Text(text = "Q ${state.questionNumber + 1}/${state.total} · ⚡ Memory Flash", fontSize = 11.sp, color = Color.White.copy(0.38f), modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(8.dp))
                if (state.phase == FlashPhase.SHOW) {
                    Text(text = "Remember this equation!", fontSize = 14.sp, color = Color.White.copy(0.6f), modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.questionText,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Disappears in ${state.showCountdown.let { if (it == it.toLong().toFloat()) it.toLong().toString() else String.format("%.1f", it) }}s…",
                        fontSize = 14.sp,
                        color = Amber400,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                } else {
                    Text(text = "Now type the answer from memory!", fontSize = 14.sp, color = Amber400, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "???",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(0.2f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().blur(4.dp),
                    )
                }
            }

            if (state.phase == FlashPhase.INPUT) {
                Spacer(modifier = Modifier.height(10.dp))
                NumpadPanel(
                    displayValue = when (state.answerState) {
                        AnswerState.CORRECT -> "✓ ${state.correctAnswer}"
                        AnswerState.WRONG, AnswerState.TIMEOUT -> "✗ ${state.correctAnswer}"
                        else -> state.inputValue
                    },
                    displayState = when (state.answerState) {
                        AnswerState.CORRECT -> InputState.Correct; AnswerState.WRONG, AnswerState.TIMEOUT -> InputState.Wrong; else -> InputState.Idle
                    },
                    onKey = viewModel::appendKey,
                    onDelete = viewModel::deleteKey,
                    onSubmit = viewModel::submit,
                )
            }
            if (state.feedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = state.feedback, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (state.answerState == AnswerState.CORRECT) Green400 else Red400, textAlign = TextAlign.Center)
            }
        }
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
