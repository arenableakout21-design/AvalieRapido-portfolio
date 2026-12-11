package com.avalierapido.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avalierapido.app.ui.icons.AvalieEmblemIcon
import com.avalierapido.app.ui.theme.LocalAppAccent
import com.avalierapido.app.ui.theme.ObsidianBg
import com.avalierapido.app.ui.theme.ObsidianTextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Abertura rápida (~0.55s) harmonizada com a cor ativa do cartão.
 */
@Composable
fun SplashOverlay(onFinished: () -> Unit) {
    val accent = LocalAppAccent.current
    val emblemScale = remember { Animatable(0.82f) }
    val emblemAlpha = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            emblemScale.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            emblemAlpha.animateTo(1f, tween(220))
        }
        launch {
            ringProgress.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
        }
        delay(400)
        overlayAlpha.animateTo(0f, tween(150))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(ObsidianBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(230.dp)) {
            val r1 = size.minDimension * 0.25f + size.minDimension * 0.26f * ringProgress.value
            val r2 = size.minDimension * 0.18f + size.minDimension * 0.34f * ringProgress.value
            val ringAlpha = (1f - ringProgress.value).coerceIn(0f, 1f) * 0.45f
            drawCircle(
                color = accent.primary.copy(alpha = ringAlpha),
                radius = r1,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = accent.primaryLight.copy(alpha = ringAlpha * 0.6f),
                radius = r2,
                style = Stroke(width = 1.5f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(emblemScale.value)
                .alpha(emblemAlpha.value)
        ) {
            AvalieEmblemIcon(
                goldGradient = accent.isGold,
                tint = accent.primary,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Avalie",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Aí",
                    color = accent.primary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CARTÃO NFC • WALLET BLACK",
                color = ObsidianTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.2.sp
            )
        }
    }
}
