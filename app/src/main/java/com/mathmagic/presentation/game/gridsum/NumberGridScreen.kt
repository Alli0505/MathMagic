package com.mathmagic.presentation.game.gridsum

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.mathmagic.domain.model.GridCell
import com.mathmagic.presentation.components.*
import com.mathmagic.presentation.game.classic.AnswerState
import com.mathmagic.presentation.theme.*

@Composable
fun NumberGridScreen(
    difficulty: String,
    onFinish: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit,
    viewModel: NumberGridViewModel = hiltViewModel(),
) {
    LaunchedEffect(difficulty) { viewModel.init(difficulty) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is GridEvent.Finished) onFinish(event.difficulty, event.points, event.score, event.total)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedSum = state.cells.filter { it.isSelected }.sumOf { it.value }

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top bar
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BackButton(onBack)
                ProgressBar(progress = state.questionNumber.toFloat() / state.total, color = Amber400, modifier = Modifier.weight(1f))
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

            // Target
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(0.08f))
                    .border(1.dp, Color.White.copy(0.14f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Find numbers that add up to: ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "${state.target}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Amber400)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(state.columns),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                userScrollEnabled = false,
            ) {
                items(state.cells) { cell ->
                    GridCellItem(cell = cell, showResult = state.showResult, onClick = { viewModel.toggleCell(cell.index) })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Sum status
            val sumColor = when {
                selectedSum == state.target -> Green400
                selectedSum > state.target -> Red400
                else -> Amber400
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(0.06f))
                    .border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row {
                        Text(text = "$selectedSum", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = sumColor)
                        if (selectedSum == state.target) Text(text = " ✓", fontSize = 28.sp, color = sumColor)
                        else if (selectedSum > state.target) Text(text = " (too big!)", fontSize = 18.sp, color = sumColor)
                    }
                    Text(text = "${state.cells.count { it.isSelected }} numbers selected", fontSize = 12.sp, color = Color.White.copy(0.5f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(0.10f))
                        .border(1.dp, Color.White.copy(0.18f), RoundedCornerShape(14.dp))
                        .clickable { viewModel.clearSelection() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(text = "🔄 Clear", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Purple700, Pink500)))
                        .clickable { viewModel.submit() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(text = "✓ Submit Answer", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            }

            if (state.feedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = state.feedback, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (state.answerState == AnswerState.CORRECT) Green400 else Red400, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun GridCellItem(cell: GridCell, showResult: Boolean, onClick: () -> Unit) {
    val (bg, border) = when {
        showResult && cell.isSelected && cell.isSolution -> Green400.copy(0.25f) to Green400
        showResult && cell.isSelected && !cell.isSolution -> Red400.copy(0.2f) to Red400
        showResult && !cell.isSelected && cell.isSolution -> Green400.copy(0.25f) to Green400
        cell.isSelected -> Color(0x597C3AED) to Purple400
        else -> Color.White.copy(0.09f) to Color.White.copy(0.17f)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(14.dp))
            .then(if (!showResult) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 16.dp, horizontal = 8.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "${cell.value}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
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
