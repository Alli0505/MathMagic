package com.mathmagic.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathmagic.domain.model.Difficulty
import com.mathmagic.presentation.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MagicBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0A0030), Color(0xFF110040), Color(0xFF0A1040), Color(0xFF001428))
                )
            )
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SurfaceAlpha17,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceAlpha08)
            .border(1.5.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun TimerRing(
    timeLeft: Int,
    timeMax: Int,
    modifier: Modifier = Modifier,
) {
    val ratio = if (timeMax > 0) timeLeft.toFloat() / timeMax.toFloat() else 0f
    val color = when {
        ratio > 0.5f -> Green400
        ratio > 0.25f -> Amber400
        else -> Red400
    }
    val flash = timeLeft in 1..3
    val alpha by rememberInfiniteTransition(label = "flash").animateFloat(
        initialValue = 1f, targetValue = if (flash) 0.35f else 1f,
        animationSpec = if (flash) infiniteRepeatable(tween(500)) else infiniteRepeatable(tween(1000)),
        label = "alpha",
    )
    Box(
        modifier = modifier.size(58.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            drawArc(color = Color.White.copy(alpha = 0.1f), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
            drawArc(color = color.copy(alpha = alpha), startAngle = -90f, sweepAngle = 360f * ratio, useCenter = false, style = stroke)
        }
        Text(
            text = maxOf(0, timeLeft).toString(),
            color = color.copy(alpha = alpha),
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun ProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(7.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f)),
    ) {
        val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(450), label = "progress")
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun DifficultyChip(difficulty: Difficulty) {
    val (bg, text) = if (difficulty == Difficulty.EASY)
        Color(0x2E10B981) to Color(0xFF34D399)
    else
        Color(0x2EEF4444) to Color(0xFFF87171)
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, text.copy(alpha = 0.25f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(
            text = if (difficulty == Difficulty.EASY) "😊 Easy" else "🔥 Hard",
            color = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun StreakChip(streak: Int) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(Amber400, Red500)))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(text = "🔥 $streak streak!", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NumpadKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    keyStyle: NumpadKeyStyle = NumpadKeyStyle.Normal,
) {
    val (bg, border, textColor) = when (keyStyle) {
        NumpadKeyStyle.Normal -> Triple(Color.White.copy(0.10f), Color.White.copy(0.16f), Color.White)
        NumpadKeyStyle.Delete -> Triple(Red400.copy(0.15f), Red400.copy(0.30f), Red400)
        NumpadKeyStyle.Submit -> Triple(null, null, Color.White)
        NumpadKeyStyle.Fraction -> Triple(Amber400.copy(0.15f), Amber400.copy(0.30f), Amber400)
    }
    val modWithBg = if (keyStyle == NumpadKeyStyle.Submit) {
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Purple700, Pink500)))
            .border(0.dp, Color.Transparent, RoundedCornerShape(14.dp))
    } else {
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg ?: Color.Transparent)
            .border(1.dp, border ?: Color.Transparent, RoundedCornerShape(14.dp))
    }
    Box(
        modifier = modWithBg
            .padding(vertical = 14.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

enum class NumpadKeyStyle { Normal, Delete, Submit, Fraction }

@Composable
fun HintCard(hint: String?, isLoading: Boolean, modifier: Modifier = Modifier) {
    if (!isLoading && hint == null) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x1A6366F1))
            .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = "💡 MathMagic Hint",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF818CF8),
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (isLoading) {
            val pulse by rememberInfiniteTransition(label = "hint_pulse").animateFloat(
                initialValue = 0.4f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
                label = "hint_alpha",
            )
            Text(
                text = "Thinking of a hint for you...",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = pulse),
                fontWeight = FontWeight.Medium,
            )
        } else if (hint != null) {
            Text(
                text = hint,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.9f),
                lineHeight = 19.sp,
            )
        }
    }
}

@Composable
fun CoachCard(message: String?, isLoading: Boolean, modifier: Modifier = Modifier) {
    if (!isLoading && message == null) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x1A10B981))
            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = "🤖 Coach MathBot",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF34D399),
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (isLoading) {
            val pulse by rememberInfiniteTransition(label = "coach_pulse").animateFloat(
                initialValue = 0.4f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "coach_alpha",
            )
            Text(
                text = "Preparing your personalized coaching...",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = pulse),
                fontWeight = FontWeight.Medium,
            )
        } else if (message != null) {
            Text(
                text = message,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.9f),
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
fun NumpadDisplay(value: String, state: InputState, modifier: Modifier = Modifier) {
    val (bg, border, textColor) = when (state) {
        InputState.Correct -> Triple(Green400.copy(0.12f), Green400, Green400)
        InputState.Wrong -> Triple(Red400.copy(0.10f), Red400, Red400)
        InputState.Idle -> Triple(Color.White.copy(0.08f), Color.White.copy(0.15f), Color.White)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = value.ifEmpty { "_" },
            color = textColor,
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp,
        )
    }
}

enum class InputState { Idle, Correct, Wrong }

@Composable
fun FractionPie(numerator: Int, denominator: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(130.dp)) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        for (i in 0 until denominator) {
            val startAngle = (i.toFloat() / denominator) * 360f - 90f
            val sweepAngle = 360f / denominator
            val fill = if (i < numerator) Color(0xD9FBBF24) else Color.White.copy(alpha = 0.07f)
            drawArc(color = fill, startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true)
            drawArc(color = Color.White.copy(0.2f), startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true, style = Stroke(2.5.dp.toPx()))
        }
        drawCircle(color = Color(0x66FBBF24), radius = r, style = Stroke(2.dp.toPx()))
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    gradient: Brush,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(gradient)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
