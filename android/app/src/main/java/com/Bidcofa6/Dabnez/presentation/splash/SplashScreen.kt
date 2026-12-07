package com.Bidcofa6.Dabnez.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bidcofa6.Dabnez.R
import com.Bidcofa6.Dabnez.core.di.AppViewModelFactory
import com.Bidcofa6.Dabnez.core.theme.TidalPalette
import com.Bidcofa6.Dabnez.core.ui.AuroraBackground
import com.Bidcofa6.Dabnez.core.ui.AuroraBlob

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = AppViewModelFactory.Factory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition(label = "splash")
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground(
            gradient = listOf(TidalPalette.Abyss, TidalPalette.Deep, TidalPalette.Secondary),
            blobs = listOf(
                AuroraBlob(TidalPalette.Primary, 0.24f, 0.22f, 0.26f, 230.dp),
                AuroraBlob(TidalPalette.SuccessTeal, 0.16f, 0.82f, 0.70f, 190.dp)
            ),
            imageAlpha = 0.30f
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (index in 0 until 6) {
                val phase = (drift + index / 6f) % 1f
                val x = size.width * (0.18f + 0.13f * index)
                val y = size.height * (0.86f - 0.34f * phase)
                drawCircle(
                    color = TidalPalette.TextOnDarkSoft.copy(alpha = 0.5f * (1f - phase)),
                    radius = (3f + index % 3) * density,
                    center = Offset(x, y)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(260.dp)) {
                    val radii = listOf(86f, 104f, 124f)
                    val alphas = listOf(0.45f, 0.28f, 0.16f)
                    radii.forEachIndexed { index, radius ->
                        drawCircle(
                            color = TidalPalette.Primary.copy(alpha = alphas[index]),
                            radius = radius * density,
                            style = Stroke(width = 1.5f * density)
                        )
                    }
                    rotate(sweep) {
                        drawArc(
                            color = TidalPalette.SuccessTeal.copy(alpha = 0.55f),
                            startAngle = 0f,
                            sweepAngle = 48f,
                            useCenter = false,
                            style = Stroke(width = 3f * density),
                            topLeft = Offset(
                                size.width / 2f - 124f * density,
                                size.height / 2f - 124f * density
                            ),
                            size = Size(248f * density, 248f * density)
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            scaleX = breathe
                            scaleY = breathe
                        }
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = TidalPalette.Primary.copy(alpha = 0.28f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { translationY = 4f }
                )
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = TidalPalette.TextOnDark,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.TextOnDarkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = TidalPalette.Primary,
                trackColor = TidalPalette.DeepUpper
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = TidalPalette.TextOnDarkSoft.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}
