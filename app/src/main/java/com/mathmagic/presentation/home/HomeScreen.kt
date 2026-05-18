package com.mathmagic.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.presentation.components.MagicBackground
import com.mathmagic.presentation.theme.*

private val classicModes = listOf(
    GameMode.Classic.Counting to CardCounting,
    GameMode.Classic.AddSubtract to CardAddSub,
    GameMode.Classic.MultiplyDivide to CardMult,
    GameMode.Classic.Fractions to CardFraction,
)

private val challengeModes = listOf(
    GameMode.TypeIt to Brush.linearGradient(listOf(Color(0x66_7C3AED), Color(0x66_EC4899))),
    GameMode.MemoryFlash to Brush.linearGradient(listOf(Color(0x66_0891B2), Color(0x66_10B981))),
    GameMode.NumberGrid to Brush.linearGradient(listOf(Color(0x66_F59E0B), Color(0x66_EF4444))),
    GameMode.SpeedBlitz to Brush.linearGradient(listOf(Color(0x66_EC4899), Color(0x66_F59E0B))),
)

@Composable
fun HomeScreen(
    onStartClassic: (modeId: String, difficulty: String) -> Unit,
    onStartChallenge: (modeId: String, difficulty: String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        MagicBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hero
            Text(text = "🧮", fontSize = 56.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Math Magic!",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Classic games · 4 challenging modes ✨",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.55f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Difficulty toggle
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(text = "DIFFICULTY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.45f), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.width(10.dp))
                DifficultyToggle(selected = state.difficulty, onSelect = viewModel::setDifficulty)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Classic section
            SectionLabel(text = "Classic Games")
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                classicModes.take(2).forEach { (mode, color) ->
                    ClassicCard(
                        mode = mode,
                        color = color,
                        bestScore = state.bestScores[mode.highScoreKey(state.difficulty)],
                        onClick = { onStartClassic(mode.id, state.difficulty.name.lowercase()) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(11.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                classicModes.drop(2).forEach { (mode, color) ->
                    ClassicCard(
                        mode = mode,
                        color = color,
                        bestScore = state.bestScores[mode.highScoreKey(state.difficulty)],
                        onClick = { onStartClassic(mode.id, state.difficulty.name.lowercase()) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))

            // Challenge section
            SectionLabel(text = "⚡ Challenge Modes")
            Spacer(modifier = Modifier.height(10.dp))
            challengeModes.forEach { (mode, gradient) ->
                ChallengeCard(
                    mode = mode,
                    gradient = gradient,
                    bestScore = state.bestScores[mode.highScoreKey(state.difficulty)],
                    onClick = { onStartChallenge(mode.id, state.difficulty.name.lowercase()) },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "✨ Ages 6–9 · All scores saved locally",
                fontSize = 11.sp,
                color = Color.White.copy(0.25f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DifficultyToggle(selected: Difficulty, onSelect: (Difficulty) -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(0.07f))
            .border(1.dp, Color.White.copy(0.13f), CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Difficulty.entries.forEach { diff ->
            val isSelected = selected == diff
            val bg = if (isSelected) {
                if (diff == Difficulty.EASY) Brush.horizontalGradient(listOf(Color(0xFF059669), Green500))
                else Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFF97316)))
            } else null
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .then(if (bg != null) Modifier.background(bg) else Modifier.background(Color.Transparent))
                    .clickable { onSelect(diff) }
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (diff == Difficulty.EASY) "😊 Easy" else "🔥 Hard",
                    color = if (isSelected) Color.White else Color.White.copy(0.4f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White.copy(0.5f),
        letterSpacing = 2.sp,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
    )
}

@Composable
private fun ClassicCard(
    mode: GameMode,
    color: Color,
    bestScore: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceAlpha08)
            .border(1.dp, SurfaceAlpha17, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(text = mode.icon, fontSize = 36.sp)
        Text(text = mode.label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.Center)
        Text(text = mode.description, fontSize = 11.sp, color = Color.White.copy(0.5f), textAlign = TextAlign.Center)
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White.copy(0.09f))
                .padding(horizontal = 9.dp, vertical = 2.dp),
        ) {
            Text(
                text = if (bestScore != null) "🏆 $bestScore pts" else "No score yet",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}

@Composable
private fun ChallengeCard(
    mode: GameMode,
    gradient: Brush,
    bestScore: Int?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .border(1.dp, Color.White.copy(0.18f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = mode.icon, fontSize = 34.sp)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = mode.label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = mode.description, fontSize = 12.sp, color = Color.White.copy(0.75f))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(0.25f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "${mode.tag}${if (bestScore != null) " · 🏆 $bestScore pts" else ""}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}
