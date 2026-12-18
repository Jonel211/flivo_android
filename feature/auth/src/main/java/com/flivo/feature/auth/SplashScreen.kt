package com.flivo.feature.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.flivo.core.designsystem.components.FlivoLogo
import com.flivo.core.designsystem.components.FlivoLogoLayout
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.network.AuthService
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SplashScreen(
    authService: AuthService,
    onNavigateToMain: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.9f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "SplashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(500),
        label = "SplashAlpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "SplashDots")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SplashRotation"
    )

    LaunchedEffect(Unit) {
        isVisible = true
        delay(1800L)
        if (authService.restoreSession()) {
            onNavigateToMain()
        } else {
            onNavigateToAuth()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFB1D8F7))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(170.dp)
                .scale(scale)
                .alpha(alpha)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(170.dp)
                    .rotate(rotation)
            ) {
                for (index in 0 until 8) {
                    val angleRad = Math.toRadians(index * 45.0 - 90.0)
                    val radiusPx = 82f
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (cos(angleRad) * radiusPx).dp.roundToPx(),
                                    y = (sin(angleRad) * radiusPx).dp.roundToPx()
                                )
                            }
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(FiColors.FiNavy.copy(alpha = (0.85f - index * 0.09f).coerceAtLeast(0.15f)))
                    )
                }
            }

            FlivoLogo(
                layout = FlivoLogoLayout.ICON_ONLY,
                iconHeight = 96.dp
            )
        }
    }
}
