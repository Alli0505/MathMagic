package com.mathmagic.presentation.game.blitz

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
fun SpeedBlitzScreen(
    difficulty: String,
    onFinish: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    viewModel: SpeedBlitzViewModel = hiltViewModel(),
) {
    LaunchedEffect(difficulty) { viewModel.init(difficulty) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is BlitzEvent.Finished) onFinish(event.difficulty, event.points, event.score, event.total)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state.questions.getOrNull(state.currentIndex)

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BackButton(onBack)
                ProgressBar(
                    progress = state.currentIndex.toFloat() / state.total,
                    color = Pink500,
                    modifier = Modifier.weight(1f),
                )
                Text(text = "⭐ ${state.score}/${state.currentIndex}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(0.07f))
                    .border(1.dp, Color.White.copy(0.12f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                BlitzStat(value = "${state.currentIndex + 1}/${state.total}", label = "Question")
                BlitzStat(value = "${state.score}", label = "Correct", valueColor = Green400)
                BlitzStat(value = "${state.points}", label = "Points", valueColor = Amber400)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Draining timer bar
            val animProgress by animateFloatAsState(
                targetValue = state.timerSeconds.toFloat() / state.timerMax.toFloat(),
                animationSpec = tween(950, easing = LinearEasing),
                label = "blitz_bar",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(0.12f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animProgress)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Purple700, Pink500))),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Big equation
            val eqColor = when (state.answerState) {
                AnswerState.CORRECT -> Green400; AnswerState.WRONG -> Red400; else -> Color.White
            }
            current?.let { (q, _) ->
                Text(
                    text = q,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = eqColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(text = "Type and press ✓", fontSize = 13.sp, color = Color.White.copy(0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // Numpad
            NumpadPanel(
                displayValue = when (state.answerState) {
                    AnswerState.CORRECT -> "✓ ${current?.second}"
                    AnswerState.WRONG -> "✗ ${current?.second}"
                    else -> state.inputValue
                },
                displayState = when (state.answerState) {
                    AnswerState.CORRECT -> InputState.Correct; AnswerState.WRONG -> InputState.Wrong; else -> InputState.Idle
                },
                onKey = viewModel::appendKey,
                onDelete = viewModel::deleteKey,
                onSubmit = viewModel::submit,
            )
        }
    }
}

@Composable
private fun BlitzStat(value: String, label: String, valueColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
        Text(text = label, fontSize = 11.sp, color = Color.White.copy(0.45f))
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(0.10f))
            .border(1.dp, Color.White.copy(0.18f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    ) {
        Text(text = "← Home", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
