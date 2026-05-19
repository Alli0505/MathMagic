package com.mathmagic.presentation.game.typeit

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
import com.mathmagic.presentation.components.*
import com.mathmagic.presentation.game.classic.AnswerState
import com.mathmagic.presentation.theme.*

@Composable
fun TypeItScreen(
    difficulty: String,
    onFinish: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    viewModel: TypeItViewModel = hiltViewModel(),
) {
    LaunchedEffect(difficulty) { viewModel.init(difficulty) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is TypeItEvent.Finished) onFinish(event.difficulty, event.points, event.score, event.total)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BackButton(onBack)
                ProgressBar(progress = state.questionNumber.toFloat() / state.total, color = Purple400, modifier = Modifier.weight(1f))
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

            // Question card
            val borderColor = when (state.answerState) {
                AnswerState.CORRECT -> Green400; AnswerState.WRONG, AnswerState.TIMEOUT -> Red400; else -> SurfaceAlpha17
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = borderColor) {
                Text(text = "Q ${state.questionNumber + 1}/${state.total} · ⌨️ Type It", fontSize = 11.sp, color = Color.White.copy(0.38f), modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "What is the answer?", fontSize = 14.sp, color = Color.White.copy(0.78f), modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = state.questionText, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Numpad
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
            if (state.feedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = state.feedback, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (state.answerState == AnswerState.CORRECT) Green400 else Red400, textAlign = TextAlign.Center)
            }
            if (state.answerState == AnswerState.WRONG || state.answerState == AnswerState.TIMEOUT) {
                Spacer(modifier = Modifier.height(6.dp))
                HintCard(hint = state.hint, isLoading = state.isLoadingHint)
            }
        }
    }
}

@Composable
fun NumpadPanel(
    displayValue: String,
    displayState: InputState,
    onKey: (String) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(0.06f))
            .border(1.dp, Color.White.copy(0.13f), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NumpadDisplay(value = displayValue, state = displayState, modifier = Modifier.fillMaxWidth())
        // Row 1: 7 8 9 ⌫
        NumpadRow {
            NumpadKey("7", { onKey("7") }, modifier = Modifier.weight(1f))
            NumpadKey("8", { onKey("8") }, modifier = Modifier.weight(1f))
            NumpadKey("9", { onKey("9") }, modifier = Modifier.weight(1f))
            NumpadKey("⌫", onDelete, modifier = Modifier.weight(1f), keyStyle = NumpadKeyStyle.Delete)
        }
        // Row 2: 4 5 6 /
        NumpadRow {
            NumpadKey("4", { onKey("4") }, modifier = Modifier.weight(1f))
            NumpadKey("5", { onKey("5") }, modifier = Modifier.weight(1f))
            NumpadKey("6", { onKey("6") }, modifier = Modifier.weight(1f))
            NumpadKey("⁄", { onKey("/") }, modifier = Modifier.weight(1f), keyStyle = NumpadKeyStyle.Fraction)
        }
        // Row 3: 1 2 3 [blank]
        NumpadRow {
            NumpadKey("1", { onKey("1") }, modifier = Modifier.weight(1f))
            NumpadKey("2", { onKey("2") }, modifier = Modifier.weight(1f))
            NumpadKey("3", { onKey("3") }, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
        // Row 4: 0 [blank] ✓ Submit (span 2)
        NumpadRow {
            NumpadKey("0", { onKey("0") }, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
            NumpadKey("✓ Submit", onSubmit, modifier = Modifier.weight(2f), keyStyle = NumpadKeyStyle.Submit)
        }
    }
}

@Composable
private fun NumpadRow(content: @Composable RowScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)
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
