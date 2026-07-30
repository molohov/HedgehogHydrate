package com.hedgehog.hydrate.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.hedgehog.hydrate.domain.MascotMood
import com.hedgehog.hydrate.ui.theme.HedgehogBrown
import com.hedgehog.hydrate.ui.theme.HedgehogSpine
import com.hedgehog.hydrate.ui.theme.WarmPeach
import com.hedgehog.hydrate.ui.theme.WaterBlue

@Composable
fun HedgehogMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
) {
    val bounce by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.HappySip -> 1.08f
            MascotMood.GoalReached -> 1.12f
            MascotMood.Idle -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "mascotBounce",
    )

    Canvas(modifier = modifier.size(140.dp)) {
        val w = size.width
        val h = size.height
        val scale = bounce

        drawCircle(
            color = WarmPeach.copy(alpha = 0.25f),
            radius = w * 0.42f * scale,
            center = Offset(w * 0.5f, h * 0.58f),
        )

        val bodyPath = Path().apply {
            addOval(
                Rect(
                    left = w * 0.18f,
                    top = h * 0.28f * (2f - scale),
                    right = w * 0.82f,
                    bottom = h * 0.78f,
                ),
            )
        }
        drawPath(bodyPath, color = HedgehogBrown)

        for (i in 0..7) {
            val angle = Math.toRadians((-120 + i * 18).toDouble())
            val cx = w * 0.5f + (kotlin.math.cos(angle) * w * 0.28f).toFloat()
            val cy = h * 0.35f + (kotlin.math.sin(angle) * h * 0.18f).toFloat()
            drawLine(
                color = HedgehogSpine,
                start = Offset(cx, cy),
                end = Offset(cx, cy - h * 0.12f),
                strokeWidth = 4f,
            )
        }

        drawCircle(
            color = WarmPeach,
            radius = w * 0.16f,
            center = Offset(w * 0.72f, h * 0.58f),
        )

        val eyeY = h * 0.52f
        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.42f, eyeY))
        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.58f, eyeY))
        drawCircle(color = Color.Black, radius = w * 0.022f, center = Offset(w * 0.43f, eyeY))
        drawCircle(color = Color.Black, radius = w * 0.022f, center = Offset(w * 0.59f, eyeY))

        if (mood == MascotMood.HappySip || mood == MascotMood.GoalReached) {
            drawArc(
                color = Color(0xFF5A3820),
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(w * 0.42f, h * 0.56f),
                size = Size(w * 0.16f, h * 0.08f),
                style = Stroke(width = 3f),
            )
        } else {
            drawCircle(color = Color(0xFF5A3820), radius = 2.5f, center = Offset(w * 0.5f, h * 0.6f))
        }

        if (mood != MascotMood.Idle) {
            drawCircle(
                color = WaterBlue.copy(alpha = 0.85f),
                radius = w * 0.06f,
                center = Offset(w * 0.78f, h * 0.72f),
            )
        }
    }
}
