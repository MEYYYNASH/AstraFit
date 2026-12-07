package com.meyastra.astrafit.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.meyastra.astrafit.ui.theme.AstraMascotSticker
import com.meyastra.astrafit.ui.theme.LocalAstraGlassEnabled
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
import kotlinx.coroutines.delay

/**
 * Checks Android's system reduced-motion setting (ANIMATOR_DURATION_SCALE == 0f).
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Tactile spring scale press animation respecting reduced-motion.
 */
fun Modifier.bouncyClickable(
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) pressedScale else 1f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncyScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            onClick = onClick
        )
}

/**
 * Clean staggered entrance animation for screen sections; renders immediately when reduced-motion is enabled.
 */
@Composable
fun StaggeredSection(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) {
        Box(modifier = modifier) { content() }
        return
    }

    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        ) + slideInVertically(
            initialOffsetY = { (it * 0.10f).toInt().coerceIn(12, 36) },
            animationSpec = spring(
                dampingRatio = 0.84f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    ) {
        content()
    }
}

/**
 * Smooth animated integer counter (e.g. 0% -> 87%) on mount and value updates.
 */
@Composable
fun AnimatedIntText(
    targetValue: Int,
    suffix: String = "",
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { started = true }

    val animatedVal by animateIntAsState(
        targetValue = if (started) targetValue else 0,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "animatedCounter"
    )

    Text(
        text = "$animatedVal$suffix",
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier
    )
}

/**
 * Animated circular progress ring that sweeps from 0 to target on screen open.
 */
@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp,
    strokeWidth: Dp,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    durationMillis: Int = 780,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { started = true }

    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = if (started) clamped else 0f,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = durationMillis,
            easing = FastOutSlowInEasing
        ),
        label = "ringProgress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/**
 * Animated horizontal progress bar that fills on screen open.
 */
@Composable
fun AnimatedProgressBar(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    durationMillis: Int = 700
) {
    val reducedMotion = rememberReducedMotion()
    var started by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { started = true }

    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = if (started) clamped else 0f,
        animationSpec = if (reducedMotion) snap() else tween(
            durationMillis = durationMillis,
            easing = FastOutSlowInEasing
        ),
        label = "barProgress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = radius
        )
        if (animatedProgress > 0.005f) {
            drawRoundRect(
                color = activeColor,
                size = Size(width = (size.width * animatedProgress).coerceAtLeast(size.height), height = size.height),
                cornerRadius = radius
            )
        }
    }
}

/**
 * Shimmer loading placeholder block that respects reduced-motion.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    isDark: Boolean = false
) {
    val reducedMotion = rememberReducedMotion()
    val baseColor = if (isDark) Color(0xFF1F241D) else Color(0xFFE7EBE2)
    val highlightColor = if (isDark) Color(0xFF2D342A) else Color(0xFFF5F7F2)

    if (reducedMotion) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(baseColor)
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateX by transition.animateFloat(
        initialValue = -320f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val brush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(translateX, 0f),
        end = Offset(translateX + 280f, 120f)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

/**
 * Crisp live GPS indicator dot with an expanding sonar pulse ring when active (static under reduced-motion).
 */
@Composable
fun LivePulseDot(
    color: Color,
    isPulsing: Boolean,
    dotSize: Dp = 9.dp,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val shouldPulse = isPulsing && !reducedMotion

    val infiniteTransition = rememberInfiniteTransition(label = "livePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(dotSize * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        if (shouldPulse) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Lightweight, 60fps ambient aurora glow backdrop behind screens so Liquid Glass cards
 * visibly catch subtle color refractions without expensive RenderEffect blur overdraw.
 */
@Composable
fun AmbientGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAstraPalette.current
    val glassEnabled = LocalAstraGlassEnabled.current
    val reducedMotion = rememberReducedMotion()

    val infiniteTransition = rememberInfiniteTransition(label = "ambientGlassOrbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientDrift"
    )
    val effectiveDrift = if (reducedMotion || !glassEnabled) 0.5f else drift

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        if (glassEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val accentAlphaTop = if (palette.isDark) 0.22f else 0.18f
                val accentAlphaMid = if (palette.isDark) 0.13f else 0.11f

                // Top-right luminous theme accent aurora orb
                val orb1Center = Offset(
                    x = size.width * (0.82f + 0.06f * effectiveDrift),
                    y = size.height * (0.08f + 0.03f * effectiveDrift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = accentAlphaTop),
                            palette.highlightCard.copy(alpha = accentAlphaMid * 0.6f),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = orb1Center
                )

                // Mid-left soft frosted refraction wash
                val orb2Center = Offset(
                    x = size.width * (0.12f - 0.05f * effectiveDrift),
                    y = size.height * (0.42f + 0.04f * (1f - effectiveDrift))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.highlightCard.copy(alpha = if (palette.isDark) 0.34f else 0.52f),
                            palette.accent.copy(alpha = accentAlphaMid * 0.65f),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = orb2Center
                )

                // Bottom-right ambient prism glow behind floating glass dock
                val orb3Center = Offset(
                    x = size.width * (0.78f - 0.06f * effectiveDrift),
                    y = size.height * 0.88f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = accentAlphaMid * 1.1f),
                            Color.Transparent
                        ),
                        center = orb3Center,
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = orb3Center
                )
            }
        }
        content()
    }
}

/**
 * Full Clean Liquid Glass card surface with frosted translucent depth, diagonal specular rim,
 * subtle top light sweep, soft floating shadow, and automatic crisp fallback when Glass UI is off.
 */
@Composable
fun AstraGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    accentTint: Color? = null,
    backgroundOverride: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalAstraPalette.current
    val glassEnabled = LocalAstraGlassEnabled.current
    val shape = RoundedCornerShape(cornerRadius)
    val tintColor = accentTint ?: palette.accent

    val glassSurfaceModifier = if (backgroundOverride != null) {
        Modifier
            .shadow(
                elevation = if (glassEnabled) 6.dp else 2.dp,
                shape = shape,
                ambientColor = tintColor.copy(alpha = 0.22f),
                spotColor = tintColor.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(backgroundOverride)
            .then(
                if (glassEnabled) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.55f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
    } else if (glassEnabled) {
        val topFill = if (palette.isDark) {
            palette.card.copy(alpha = 0.78f)
        } else {
            Color.White.copy(alpha = 0.84f)
        }
        val bottomFill = if (palette.isDark) {
            palette.card.copy(alpha = 0.62f)
        } else {
            palette.card.copy(alpha = 0.70f)
        }
        val topRim = if (palette.isDark) {
            Color.White.copy(alpha = 0.24f)
        } else {
            Color.White.copy(alpha = 0.96f)
        }
        val bottomRim = if (palette.isDark) {
            tintColor.copy(alpha = 0.28f)
        } else {
            tintColor.copy(alpha = 0.22f)
        }
        val shadowTint = if (palette.isDark) {
            Color.Black.copy(alpha = 0.42f)
        } else {
            tintColor.copy(alpha = 0.16f)
        }

        Modifier
            .shadow(
                elevation = if (palette.isDark) 8.dp else 6.dp,
                shape = shape,
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topFill, bottomFill)
                )
            )
            .drawWithContent {
                drawContent()
                // Crisp inner top specular refraction band
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.42f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.30f
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(topRim, bottomRim)
                ),
                shape = shape
            )
    } else {
        Modifier
            .clip(shape)
            .background(palette.card)
            .border(
                width = 1.dp,
                color = palette.secondary.copy(alpha = 0.14f),
                shape = shape
            )
    }

    val interactiveModifier = if (onClick != null) {
        Modifier.bouncyClickable(pressedScale = 0.98f, onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(glassSurfaceModifier)
            .then(interactiveModifier),
        content = content
    )
}

/**
 * Playful floating cute mascot sticker (Panda, Cat, Bunny, Shiba, Fox) with gentle vertical
 * levitation and a joyful bouncy wiggle pop whenever the user taps it.
 */
@Composable
fun FloatingMascotSticker(
    sticker: AstraMascotSticker,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    showGlassRing: Boolean = true,
    onTap: (() -> Unit)? = null
) {
    val drawableRes = sticker.drawableRes ?: return
    val palette = LocalAstraPalette.current
    val reducedMotion = rememberReducedMotion()
    var bounceTrigger by remember { mutableIntStateOf(0) }
    var isPopping by remember { mutableStateOf(false) }

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            isPopping = true
            delay(260)
            isPopping = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mascotFloat")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBob"
    )
    val tapScale by animateFloatAsState(
        targetValue = if (isPopping) 1.16f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascotPopScale"
    )
    val tapTilt by animateFloatAsState(
        targetValue = if (isPopping) {
            if (bounceTrigger % 2 == 0) 9f else -9f
        } else {
            0f
        },
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.38f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascotPopTilt"
    )

    val ringBg = if (palette.isDark) {
        sticker.tintAccent.copy(alpha = 0.22f)
    } else {
        sticker.tintAccent.copy(alpha = 0.16f)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = if (reducedMotion) 0f else floatOffset
                scaleX = tapScale
                scaleY = tapScale
                rotationZ = tapTilt
            }
            .clip(CircleShape)
            .then(
                if (showGlassRing) {
                    Modifier
                        .background(ringBg)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (palette.isDark) 0.45f else 0.95f),
                                    sticker.tintAccent.copy(alpha = 0.55f)
                                )
                            ),
                            shape = CircleShape
                        )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                bounceTrigger += 1
                onTap?.invoke()
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = sticker.labelEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}
