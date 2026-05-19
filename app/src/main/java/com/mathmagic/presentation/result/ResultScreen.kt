package com.mathmagic.presentation.result

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathmagic.domain.model.HighScore
import com.mathmagic.presentation.components.CoachCard
import com.mathmagic.presentation.components.MagicBackground
import com.mathmagic.presentation.theme.*

private fun gameModeLabel(id: String) = when (id) {
    "counting" -> "Counting"
    "addition" -> "Add & Subtract"
    "multiplication" -> "Multiply & Divide"
    "fractions" -> "Fractions"
    "typeit" -> "Type It!"
    "memory" -> "Memory Flash"
    "gridsum" -> "Number Grid"
    "blitz" -> "Speed Blitz"
    else -> id
}

private fun modeColor(id: String) = when (id) {
    "counting" -> CardCounting
    "addition" -> CardAddSub
    "multiplication" -> CardMult
    "fractions" -> CardFraction
    else -> Purple400
}

@Composable
fun ResultScreen(
    modeId: String,
    difficulty: String,
    points: Int,
    score: Int,
    total: Int,
    onPlayAgain: (String, String) -> Unit,
    onHome: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel(),
) {
    LaunchedEffect(modeId, difficulty, points) { viewModel.load(modeId, difficulty, points, score, total) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val pct = score.toFloat() / total
    val (icon, title, msg) = when {
        pct >= 0.9f -> Triple("🏆", "Math Wizard!", "Incredible performance!")
        pct >= 0.7f -> Triple("🌟", "Great job!", "You're doing really well!")
        pct >= 0.5f -> Triple("😊", "Good try!", "Keep practicing!")
        else -> Triple("💪", "Keep going!", "Practice makes perfect!")
    }
    val stars = when {
        pct >= 0.9f -> 3; pct >= 0.7f -> 2; pct >= 0.5f -> 1; else -> 0
    }
    val color = modeColor(modeId)

    val bounce by rememberInfiniteTransition(label = "bounce").animateFloat(
        initialValue = 0f, targetValue = -12f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bounce_float",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(0.09f))
                    .border(1.5.dp, Color.White.copy(0.18f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Text(text = icon, fontSize = 60.sp, modifier = Modifier.graphicsLayer { translationY = bounce })
                Text(text = title, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
                Text(text = msg, fontSize = 14.sp, color = Color.White.copy(0.7f), textAlign = TextAlign.Center)

                if (state.isNewRecord) {
                    val recPulse by rememberInfiniteTransition(label = "rec").animateFloat(
                        initialValue = 1f, targetValue = 1.07f,
                        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                        label = "rec_pulse",
                    )
                    Text(
                        text = "🏆 New Best Score!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Amber400,
                        modifier = Modifier.graphicsLayer { scaleX = recPulse; scaleY = recPulse },
                    )
                }

                // Score box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(0.07f))
                        .border(1.dp, Color.White.copy(0.11f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 28.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = "$points pts", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = color)
                    Text(text = "$score/$total correct · ${if (difficulty == "hard") "🔥 Hard" else "😊 Easy"} · ${gameModeLabel(modeId)}", fontSize = 12.sp, color = Color.White.copy(0.45f))
                    Text(text = "⭐".repeat(stars) + "☆".repeat(3 - stars), fontSize = 26.sp, letterSpacing = 7.sp)
                }

                // High scores
                if (state.topScores.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(0.04f))
                            .border(1.dp, Color.White.copy(0.09f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(text = "📊 Best Scores — ${gameModeLabel(modeId)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.55f))
                        Spacer(modifier = Modifier.height(4.dp))
                        state.topScores.forEachIndexed { i, hs ->
                            HighScoreRow(rank = i, score = hs, total = total, color = color)
                        }
                    }
                }

                // AI Coach card
                CoachCard(
                    message = state.coachMessage,
                    isLoading = state.isLoadingCoach,
                )

                // Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Purple700, Pink500)))
                            .clickable { onPlayAgain(modeId, difficulty) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(text = "Play Again 🔄", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.11f))
                            .border(1.dp, Color.White.copy(0.2f), CircleShape)
                            .clickable(onClick = onHome)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(text = "Home 🏠", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun HighScoreRow(rank: Int, score: HighScore, total: Int, color: Color) {
    val medals = listOf("🥇", "🥈", "🥉", "4", "5")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = medals.getOrElse(rank) { "${rank + 1}" }, fontSize = 13.sp)
        Text(text = "${score.correct}/${total} correct", fontSize = 12.sp, color = Color.White.copy(0.6f), modifier = Modifier.weight(1f))
        Text(text = "${score.points} pts", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = score.date, fontSize = 11.sp, color = Color.White.copy(0.33f))
    }
}
