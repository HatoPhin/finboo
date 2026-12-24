package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.FinbooEditionManager
import com.example.R
import com.example.ui.theme.FinbooIconBackdrop

@Composable
fun FinbooSplashOverlay(
    visible: Boolean,
    loadProgress: Float,
    isDark: Boolean,
    edition: String = FinbooEditionManager.EDITION_PUBLIC,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val loadingDesc = stringResource(R.string.loading_description)

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 1.03f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            ),
        modifier = modifier.fillMaxSize()
    ) {
        var appeared by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { appeared = true }

        val entranceScale by animateFloatAsState(
            targetValue = if (appeared) 1f else 0.90f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "splash_entrance_scale"
        )
        val entranceAlpha by animateFloatAsState(
            targetValue = if (appeared) 1f else 0f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            label = "splash_entrance_alpha"
        )

        val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
        val floatOffsetY by infiniteTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "emblem_float_y"
        )
        val ambientPulse by infiniteTransition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_glow_pulse"
        )

        val smoothProgress by animateFloatAsState(
            targetValue = loadProgress.coerceIn(0.14f, 1f),
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            label = "splash_progress"
        )

        val glowPrimary = colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.11f)
        val glowSoft = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.20f else 0.55f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.42f)
                    val radius = size.minDimension * 0.62f * ambientPulse
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowPrimary, glowSoft, Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
                .padding(horizontal = 32.dp, vertical = 40.dp)
                .testTag("finboo_loading_overlay")
                .semantics { contentDescription = loadingDesc }
        ) {
            // Centerpiece brand lockup
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer {
                        scaleX = entranceScale
                        scaleY = entranceScale
                        alpha = entranceAlpha
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer { translationY = floatOffsetY },
                    shape = RoundedCornerShape(30.dp),
                    color = FinbooIconBackdrop,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDark) colorScheme.outline else colorScheme.outline
                    ),
                    shadowElevation = if (isDark) 10.dp else 6.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.finboo_icon_artwork),
                            contentDescription = stringResource(R.string.app_icon_description),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.72f else 0.9f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.16f)
                    )
                ) {
                    Text(
                        text = stringResource(
                            if (edition == FinbooEditionManager.EDITION_ADMIN) {
                                R.string.splash_tagline_admin
                            } else {
                                R.string.splash_tagline_public
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom progress capsule aligned with Finboo's minimalist surface language
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .graphicsLayer { alpha = entranceAlpha },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(164.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(colorScheme.outline.copy(alpha = if (isDark) 0.9f else 0.85f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(smoothProgress)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colorScheme.primary.copy(alpha = 0.78f),
                                        colorScheme.primary
                                    )
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.splash_loading_status),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
