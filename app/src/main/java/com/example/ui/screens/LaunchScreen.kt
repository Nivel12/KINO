package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.KinoApertureLogo
import com.example.util.isSystemAnimationDisabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val KINO_LETTERS = listOf("K", "I", "N", "O")
private val LaunchGold = Color(0xFFF5B74F)

/**
 * Brand launch overlay on a pure black background matching the Android 12+ system splash.
 * Lasts ~1 second total so the app opens promptly while keeping the signature animation beats:
 *
 * - First launch (~1.0 s):
 *   1. Thin gold hexagon outline traces itself (0..220 ms)
 *   2. Six aperture blades rotate into place one after another (100..440 ms)
 *   3. Play triangle snaps in with a soft glow (340..540 ms)
 *   4. Letters K, I, N, O drop in one by one below the logo in gold (420..680 ms)
 *   5. Brief hold (680..800 ms)
 *   6. Zoom right through the "O" into the live home screen (800..1000 ms)
 *
 * - Subsequent launches (~1.0 s):
 *   Quick logo + visible gold KINO entrance, hold, and crisp fade-out.
 *
 * - Reduced/disabled system animations:
 *   Static logo + gold KINO wordmark shown briefly with no motion, then dismissed cleanly.
 */
@Composable
fun LaunchScreen(
    isFirstLaunch: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isReducedMotion = remember(context) { context.isSystemAnimationDisabled() }
    val appLogoDescription = stringResource(R.string.cd_app_logo)

    val hexOutlineProgress = remember {
        Animatable(if (isReducedMotion || !isFirstLaunch) 1f else 0f)
    }
    val bladeProgresses = remember {
        List(6) { Animatable(if (isReducedMotion || !isFirstLaunch) 1f else 0f) }
    }
    val triangleScale = remember {
        Animatable(if (isReducedMotion || !isFirstLaunch) 1f else 0f)
    }
    val triangleAlpha = remember {
        Animatable(if (isReducedMotion || !isFirstLaunch) 1f else 0f)
    }
    val triangleGlow = remember {
        Animatable(if (isReducedMotion) 0.3f else if (!isFirstLaunch) 0.5f else 0f)
    }
    val letterProgresses = remember {
        List(KINO_LETTERS.size) { Animatable(if (isReducedMotion || !isFirstLaunch) 1f else 0f) }
    }

    val quickLogoAlpha = remember { Animatable(if (!isFirstLaunch && !isReducedMotion) 0.85f else 1f) }
    val zoomScale = remember { Animatable(1f) }
    val overlayAlpha = remember { Animatable(1f) }

    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var letterOCenterFraction by remember { mutableStateOf(TransformOrigin(0.57f, 0.60f)) }

    var finished by remember { mutableStateOf(false) }
    val finishOnce: () -> Unit = {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    LaunchedEffect(isFirstLaunch, isReducedMotion) {
        if (isReducedMotion) {
            // Static logo + KINO wordmark briefly, no spin/drop/zoom choreography
            delay(300L)
            finishOnce()
            return@LaunchedEffect
        }

        if (isFirstLaunch) {
            // 0–220 ms: thin gold hexagon outline traces itself
            val outlineJob = launch {
                hexOutlineProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                )
            }

            // 100–440 ms: six aperture blades rotate into place sequentially
            val bladesJob = launch {
                delay(100L)
                val jobs = bladeProgresses.mapIndexed { index, anim ->
                    launch {
                        delay(index * 36L)
                        anim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                        )
                    }
                }
                jobs.forEach { it.join() }
            }

            // 340–540 ms: center play triangle snaps in with soft glow
            val triJob = launch {
                delay(340L)
                launch {
                    triangleAlpha.animateTo(1f, tween(durationMillis = 90))
                }
                launch {
                    triangleScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.56f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }
                launch {
                    triangleGlow.animateTo(0.95f, tween(durationMillis = 100))
                    triangleGlow.animateTo(0.45f, tween(durationMillis = 110))
                }
            }

            // 420–680 ms: letters K, I, N, O drop in one by one in gold
            val lettersJob = launch {
                delay(420L)
                val jobs = letterProgresses.mapIndexed { index, anim ->
                    launch {
                        delay(index * 35L)
                        anim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                        )
                    }
                }
                jobs.forEach { it.join() }
            }

            outlineJob.join()
            bladesJob.join()
            triJob.join()
            lettersJob.join()

            // ~120 ms hold so logo and KINO name read clearly before zooming out
            delay(120L)

            // 800–1000 ms: zoom straight through the "O" into the live home screen
            val zoomJob = launch {
                zoomScale.animateTo(
                    targetValue = 19f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                )
            }
            val fadeJob = launch {
                delay(60L)
                overlayAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                )
            }
            zoomJob.join()
            fadeJob.join()
        } else {
            // Repeat launch (~1.0 s total, logo and gold KINO name clearly visible)
            val enterJob = launch {
                quickLogoAlpha.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
            }
            enterJob.join()
            delay(580L)
            val exitJob = launch {
                launch {
                    zoomScale.animateTo(
                        targetValue = 1.08f,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    )
                }
                launch {
                    overlayAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    )
                }
            }
            exitJob.join()
        }

        finishOnce()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it }
            .graphicsLayer {
                alpha = overlayAlpha.value
                scaleX = zoomScale.value
                scaleY = zoomScale.value
                transformOrigin = if (isFirstLaunch) letterOCenterFraction else TransformOrigin.Center
            }
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = finishOnce,
            )
            .testTag("launch_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .graphicsLayer { alpha = quickLogoAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            KinoApertureLogo(
                size = 148.dp,
                hexOutlineProgress = hexOutlineProgress.value,
                bladeProgresses = bladeProgresses.map { it.value },
                triangleScale = triangleScale.value,
                triangleAlpha = triangleAlpha.value,
                triangleGlow = triangleGlow.value,
                outlineStrokeDp = 2.2.dp,
                modifier = Modifier
                    .semantics { contentDescription = appLogoDescription }
                    .testTag("launch_aperture_logo"),
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("launch_wordmark"),
            ) {
                KINO_LETTERS.forEachIndexed { index, letter ->
                    val progress = letterProgresses[index].value
                    val isLetterO = index == KINO_LETTERS.lastIndex
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                        ),
                        color = LaunchGold,
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = progress.coerceIn(0f, 1f)
                                translationY = (1f - progress) * -58f
                            }
                            .then(
                                if (isLetterO) {
                                    Modifier
                                        .onGloballyPositioned { coords ->
                                            if (rootSize.width > 0 && rootSize.height > 0) {
                                                val pos = coords.positionInRoot()
                                                val centerX = pos.x + coords.size.width / 2f
                                                val centerY = pos.y + coords.size.height / 2f
                                                letterOCenterFraction = TransformOrigin(
                                                    pivotFractionX = (centerX / rootSize.width).coerceIn(0.1f, 0.9f),
                                                    pivotFractionY = (centerY / rootSize.height).coerceIn(0.1f, 0.9f),
                                                )
                                            }
                                        }
                                        .testTag("launch_letter_o")
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }

        if (isFirstLaunch && !isReducedMotion) {
            Text(
                text = stringResource(R.string.launch_skip_hint),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.4.sp,
                    fontSize = 10.sp,
                ),
                color = Color.White.copy(alpha = 0.34f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(bottom = 26.dp),
            )
        }
    }
}
