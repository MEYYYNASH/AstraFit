package com.meyastra.astrafit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyastra.astrafit.ui.theme.AnimalBannerType
import com.meyastra.astrafit.ui.theme.AnimalPageEntranceType
import com.meyastra.astrafit.ui.theme.AnimalShadowType
import com.meyastra.astrafit.ui.theme.AnimalStyleId
import com.meyastra.astrafit.ui.theme.AnimalTapFeedbackType
import com.meyastra.astrafit.ui.theme.LocalAnimalReplayTrigger
import com.meyastra.astrafit.ui.theme.LocalAnimalStyle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// 1. 16 Custom SVG-Style Line Icons (24px grid, 2dp stroke, round caps & joins)
// ─────────────────────────────────────────────────────────────────────────────

enum class AstraIconType {
    HOME, PULSE, MAP, BARS, USER,
    RUN, BIKE, WALK, GYM,
    CLOCK, FLAME, PIN, BOLT, ARROW, SPARK, PLUS
}

@Composable
fun AstraLineIcon(
    icon: AstraIconType,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val u = this.size.width / 24f
        val sw = strokeWidth.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (icon) {
            AstraIconType.HOME -> {
                val house = Path().apply {
                    moveTo(3.5f * u, 10.5f * u)
                    lineTo(12f * u, 3.5f * u)
                    lineTo(20.5f * u, 10.5f * u)
                    lineTo(20.5f * u, 20f * u)
                    lineTo(3.5f * u, 20f * u)
                    close()
                }
                drawPath(house, tint, style = stroke)
                val door = Path().apply {
                    moveTo(9.5f * u, 20f * u)
                    lineTo(9.5f * u, 14f * u)
                    lineTo(14.5f * u, 14f * u)
                    lineTo(14.5f * u, 20f * u)
                }
                drawPath(door, tint, style = stroke)
            }

            AstraIconType.PULSE -> {
                val p = Path().apply {
                    moveTo(2.5f * u, 12.5f * u)
                    lineTo(6.8f * u, 12.5f * u)
                    lineTo(9.5f * u, 5f * u)
                    lineTo(13.5f * u, 19.5f * u)
                    lineTo(16.8f * u, 10.2f * u)
                    lineTo(18.6f * u, 12.5f * u)
                    lineTo(21.5f * u, 12.5f * u)
                }
                drawPath(p, tint, style = stroke)
            }

            AstraIconType.MAP -> {
                val m = Path().apply {
                    moveTo(3f * u, 6f * u)
                    lineTo(9f * u, 3.8f * u)
                    lineTo(15f * u, 6.2f * u)
                    lineTo(21f * u, 4f * u)
                    lineTo(21f * u, 18f * u)
                    lineTo(15f * u, 20.2f * u)
                    lineTo(9f * u, 17.8f * u)
                    lineTo(3f * u, 20f * u)
                    close()
                }
                drawPath(m, tint, style = stroke)
                drawLine(tint, Offset(9f * u, 3.8f * u), Offset(9f * u, 17.8f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(15f * u, 6.2f * u), Offset(15f * u, 20.2f * u), sw, StrokeCap.Round)
            }

            AstraIconType.BARS -> {
                drawLine(tint, Offset(5f * u, 20f * u), Offset(5f * u, 13.5f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(9.7f * u, 20f * u), Offset(9.7f * u, 9f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(14.3f * u, 20f * u), Offset(14.3f * u, 11.2f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(19f * u, 20f * u), Offset(19f * u, 4.8f * u), sw, StrokeCap.Round)
            }

            AstraIconType.USER -> {
                drawCircle(tint, radius = 4.2f * u, center = Offset(12f * u, 8f * u), style = stroke)
                val arc = Path().apply {
                    arcTo(
                        rect = Rect(4.5f * u, 14.5f * u, 19.5f * u, 25f * u),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = true
                    )
                }
                drawPath(arc, tint, style = stroke)
            }

            AstraIconType.RUN -> {
                drawCircle(tint, radius = 2.1f * u, center = Offset(15.5f * u, 5f * u), style = stroke)
                val body = Path().apply {
                    moveTo(7f * u, 10.5f * u)
                    lineTo(10.5f * u, 8.2f * u)
                    lineTo(14.2f * u, 9.6f * u)
                    lineTo(18.5f * u, 8.5f * u)
                }
                drawPath(body, tint, style = stroke)
                val torsoLeg = Path().apply {
                    moveTo(13.2f * u, 9.5f * u)
                    lineTo(11.2f * u, 14f * u)
                    lineTo(15.5f * u, 16.5f * u)
                    lineTo(14.2f * u, 20.5f * u)
                }
                drawPath(torsoLeg, tint, style = stroke)
                val backLeg = Path().apply {
                    moveTo(11.2f * u, 14f * u)
                    lineTo(7.8f * u, 16.8f * u)
                    lineTo(5f * u, 19.5f * u)
                }
                drawPath(backLeg, tint, style = stroke)
            }

            AstraIconType.BIKE -> {
                drawCircle(tint, radius = 3.8f * u, center = Offset(6.2f * u, 16.5f * u), style = stroke)
                drawCircle(tint, radius = 3.8f * u, center = Offset(17.8f * u, 16.5f * u), style = stroke)
                val frame = Path().apply {
                    moveTo(6.2f * u, 16.5f * u)
                    lineTo(11f * u, 10f * u)
                    lineTo(16.2f * u, 10f * u)
                    lineTo(17.8f * u, 16.5f * u)
                    moveTo(11f * u, 10f * u)
                    lineTo(12.2f * u, 16.2f * u)
                    lineTo(6.2f * u, 16.5f * u)
                }
                drawPath(frame, tint, style = stroke)
                drawLine(tint, Offset(15.2f * u, 7.2f * u), Offset(17.8f * u, 7.2f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(15.8f * u, 7.2f * u), Offset(16.2f * u, 10f * u), sw, StrokeCap.Round)
            }

            AstraIconType.WALK -> {
                drawCircle(tint, radius = 2.1f * u, center = Offset(12.5f * u, 5f * u), style = stroke)
                val body = Path().apply {
                    moveTo(12.2f * u, 7.5f * u)
                    lineTo(11.2f * u, 13.8f * u)
                    lineTo(8.2f * u, 20.5f * u)
                }
                drawPath(body, tint, style = stroke)
                val frontLeg = Path().apply {
                    moveTo(11.4f * u, 13.5f * u)
                    lineTo(15f * u, 16.5f * u)
                    lineTo(16.2f * u, 20.5f * u)
                }
                drawPath(frontLeg, tint, style = stroke)
                val arms = Path().apply {
                    moveTo(8f * u, 12.2f * u)
                    lineTo(11.8f * u, 9.6f * u)
                    lineTo(16f * u, 12.4f * u)
                }
                drawPath(arms, tint, style = stroke)
            }

            AstraIconType.GYM -> {
                drawLine(tint, Offset(6.5f * u, 12f * u), Offset(17.5f * u, 12f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(6.5f * u, 7.5f * u), Offset(6.5f * u, 16.5f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(4f * u, 9.2f * u), Offset(4f * u, 14.8f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(17.5f * u, 7.5f * u), Offset(17.5f * u, 16.5f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(20f * u, 9.2f * u), Offset(20f * u, 14.8f * u), sw, StrokeCap.Round)
            }

            AstraIconType.CLOCK -> {
                drawCircle(tint, radius = 8.5f * u, center = Offset(12f * u, 12f * u), style = stroke)
                val hands = Path().apply {
                    moveTo(12f * u, 7.2f * u)
                    lineTo(12f * u, 12f * u)
                    lineTo(15.6f * u, 14.2f * u)
                }
                drawPath(hands, tint, style = stroke)
            }

            AstraIconType.FLAME -> {
                val f = Path().apply {
                    moveTo(12f * u, 3.2f * u)
                    cubicTo(15.8f * u, 7.2f * u, 18.5f * u, 10.6f * u, 18.5f * u, 14.5f * u)
                    cubicTo(18.5f * u, 18.2f * u, 15.6f * u, 20.8f * u, 12f * u, 20.8f * u)
                    cubicTo(8.4f * u, 20.8f * u, 5.5f * u, 18.2f * u, 5.5f * u, 14.5f * u)
                    cubicTo(5.5f * u, 11.6f * u, 7.2f * u, 9.4f * u, 8.8f * u, 7.8f * u)
                    cubicTo(8.9f * u, 10.2f * u, 10.2f * u, 11.4f * u, 11.2f * u, 10.2f * u)
                    cubicTo(12.2f * u, 9f * u, 11.8f * u, 5.6f * u, 12f * u, 3.2f * u)
                    close()
                }
                drawPath(f, tint, style = stroke)
            }

            AstraIconType.PIN -> {
                val p = Path().apply {
                    moveTo(12f * u, 20.8f * u)
                    cubicTo(12f * u, 20.8f * u, 18.2f * u, 14.8f * u, 18.2f * u, 10.2f * u)
                    cubicTo(18.2f * u, 6.6f * u, 15.4f * u, 3.8f * u, 12f * u, 3.8f * u)
                    cubicTo(8.6f * u, 3.8f * u, 5.8f * u, 6.6f * u, 5.8f * u, 10.2f * u)
                    cubicTo(5.8f * u, 14.8f * u, 12f * u, 20.8f * u, 12f * u, 20.8f * u)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = 2.4f * u, center = Offset(12f * u, 10.2f * u), style = stroke)
            }

            AstraIconType.BOLT -> {
                val b = Path().apply {
                    moveTo(13.5f * u, 2.8f * u)
                    lineTo(5.8f * u, 13.2f * u)
                    lineTo(12f * u, 13.2f * u)
                    lineTo(10.5f * u, 21.2f * u)
                    lineTo(18.2f * u, 10.8f * u)
                    lineTo(12f * u, 10.8f * u)
                    close()
                }
                drawPath(b, tint, style = stroke)
            }

            AstraIconType.ARROW -> {
                drawLine(tint, Offset(4.5f * u, 12f * u), Offset(19f * u, 12f * u), sw, StrokeCap.Round)
                val head = Path().apply {
                    moveTo(13.5f * u, 6.5f * u)
                    lineTo(19.2f * u, 12f * u)
                    lineTo(13.5f * u, 17.5f * u)
                }
                drawPath(head, tint, style = stroke)
            }

            AstraIconType.SPARK -> {
                val s = Path().apply {
                    moveTo(12f * u, 3f * u)
                    quadraticTo(12.8f * u, 11.2f * u, 21f * u, 12f * u)
                    quadraticTo(12.8f * u, 12.8f * u, 12f * u, 21f * u)
                    quadraticTo(11.2f * u, 12.8f * u, 3f * u, 12f * u)
                    quadraticTo(11.2f * u, 11.2f * u, 12f * u, 3f * u)
                    close()
                }
                drawPath(s, tint, style = stroke)
            }

            AstraIconType.PLUS -> {
                drawLine(tint, Offset(12f * u, 5f * u), Offset(12f * u, 19f * u), sw, StrokeCap.Round)
                drawLine(tint, Offset(5f * u, 12f * u), Offset(19f * u, 12f * u), sw, StrokeCap.Round)
            }
        }
    }
}

fun AppTab.toAstraIconType(): AstraIconType = when (this) {
    AppTab.HOME -> AstraIconType.HOME
    AppTab.ACTIVITY -> AstraIconType.PULSE
    AppTab.MAP -> AstraIconType.MAP
    AppTab.PROGRESS -> AstraIconType.BARS
    AppTab.PROFILE -> AstraIconType.USER
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. 10 Original Flat Cute Vector Animal Faces (100x100 coordinate system)
// ─────────────────────────────────────────────────────────────────────────────

private val AnimalEyeDark = Color(0xFF2A2233)
private val AnimalCheekPink = Color(0xFFFF9AA8).copy(alpha = 0.70f)

@Composable
fun AnimalVectorFace(
    animal: AnimalStyleId,
    modifier: Modifier = Modifier,
    animateIdle: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    val shouldAnimate = animateIdle && !reducedMotion
    val density = LocalDensity.current

    val idleModifier = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "animalIdle_${animal.id}")
        when (animal) {
            AnimalStyleId.PANDA -> {
                // Sway rotate -3deg to 3deg, 4s ease-in-out
                val rot by transition.animateFloat(
                    initialValue = -3f,
                    targetValue = 3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pandaSway"
                )
                Modifier.graphicsLayer { rotationZ = rot }
            }

            AnimalStyleId.CAT -> {
                // Wiggle 0, -6, 0, 6, 3s
                val rot by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 3000
                            0f at 0
                            -6f at 750
                            0f at 1500
                            6f at 2250
                            0f at 3000
                        }
                    ),
                    label = "catWiggle"
                )
                Modifier.graphicsLayer { rotationZ = rot }
            }

            AnimalStyleId.BUNNY -> {
                // Hop -14dp with stretch 0.96x1.04 and squash 1.06x0.94, 1.8s
                val hopPx = with(density) { 10.dp.toPx() }
                val progress by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = LinearEasing)
                    ),
                    label = "bunnyHop"
                )
                val (ty, sx, sy) = when {
                    progress < 0.18f -> {
                        val t = progress / 0.18f
                        Triple(0f, 1f + 0.06f * t, 1f - 0.06f * t)
                    }
                    progress < 0.45f -> {
                        val t = (progress - 0.18f) / 0.27f
                        Triple(-hopPx * sin(t * PI).toFloat(), 0.96f, 1.04f)
                    }
                    progress < 0.62f -> {
                        val t = (progress - 0.45f) / 0.17f
                        Triple(0f, 1.06f - 0.06f * t, 0.94f + 0.06f * t)
                    }
                    else -> Triple(0f, 1f, 1f)
                }
                Modifier.graphicsLayer {
                    translationY = ty
                    scaleX = sx
                    scaleY = sy
                }
            }

            AnimalStyleId.SHIBA -> {
                // Stepped head-tick 0 -> -8deg -> 0, 1.2s
                val rot by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1200
                            0f at 0
                            0f at 380
                            -8f at 420
                            -8f at 820
                            0f at 860
                            0f at 1200
                        }
                    ),
                    label = "shibaTick"
                )
                Modifier.graphicsLayer { rotationZ = rot }
            }

            AnimalStyleId.FOX -> {
                // Horizontal shake 0, -5, 5, -3, 0, 1.8s
                val px5 = with(density) { 4.dp.toPx() }
                val tx by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1800
                            0f at 0
                            -px5 at 160
                            px5 at 320
                            -px5 * 0.6f at 460
                            0f at 620
                            0f at 1800
                        }
                    ),
                    label = "foxShake"
                )
                Modifier.graphicsLayer { translationX = tx }
            }

            AnimalStyleId.KOALA -> {
                // Slow breathe scale 1.0..1.05, 4s
                val sc by transition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "koalaBreathe"
                )
                Modifier.graphicsLayer {
                    scaleX = sc
                    scaleY = sc
                }
            }

            AnimalStyleId.PENGUIN -> {
                // Waddle -5..5 deg + 3dp lift, 1.2s
                val liftPx = with(density) { 3.dp.toPx() }
                val phase by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = LinearEasing)
                    ),
                    label = "penguinWaddle"
                )
                val rot = sin(phase * 2.0 * PI).toFloat() * 5f
                val lift = -kotlin.math.abs(sin(phase * 2.0 * PI).toFloat()) * liftPx
                Modifier.graphicsLayer {
                    rotationZ = rot
                    translationY = lift
                }
            }

            AnimalStyleId.TIGER -> {
                // Roar pulse resting at 1, swells 1.1 -> 0.98 at 80-90%, 2.4s
                val sc by transition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 2400
                            1f at 0
                            1f at 1850
                            1.10f at 2040
                            0.98f at 2220
                            1f at 2400
                        }
                    ),
                    label = "tigerRoar"
                )
                Modifier.graphicsLayer {
                    scaleX = sc
                    scaleY = sc
                }
            }

            AnimalStyleId.FROG -> {
                // Ribbit squish (1.1, 0.9) at midpoint of 1.1s loop
                val sx by transition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1100
                            1f at 0
                            1.10f at 550
                            1f at 1100
                        }
                    ),
                    label = "frogSquishX"
                )
                val sy by transition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1100
                            1f at 0
                            0.90f at 550
                            1f at 1100
                        }
                    ),
                    label = "frogSquishY"
                )
                Modifier.graphicsLayer {
                    scaleX = sx
                    scaleY = sy
                }
            }

            AnimalStyleId.PIGGY -> {
                // Jiggle (1.06x0.94, 0.95x1.05, 1.03x0.97), 1.6s
                val sx by transition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1600
                            1f at 0
                            1.06f at 350
                            0.95f at 700
                            1.03f at 1050
                            1f at 1400
                            1f at 1600
                        }
                    ),
                    label = "piggyJiggleX"
                )
                val sy by transition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1600
                            1f at 0
                            0.94f at 350
                            1.05f at 700
                            0.97f at 1050
                            1f at 1400
                            1f at 1600
                        }
                    ),
                    label = "piggyJiggleY"
                )
                Modifier.graphicsLayer {
                    scaleX = sx
                    scaleY = sy
                }
            }
        }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(idleModifier)) {
        val u = size.minDimension / 100f
        val ox = (size.width - u * 100f) / 2f
        val oy = (size.height - u * 100f) / 2f
        fun p(x: Float, y: Float) = Offset(ox + x * u, oy + y * u)

        fun drawCuteEye(cx: Float, cy: Float, r: Float = 5f) {
            drawCircle(AnimalEyeDark, radius = r * u, center = p(cx, cy))
            val hiR = r * 0.38f
            drawCircle(Color.White, radius = hiR * u, center = p(cx + r * 0.34f, cy - r * 0.34f))
        }

        fun drawCheeks(leftX: Float = 26f, rightX: Float = 74f, cy: Float = 62f, rx: Float = 7.2f, ry: Float = 4.6f) {
            drawOval(
                color = AnimalCheekPink,
                topLeft = p(leftX - rx, cy - ry),
                size = Size(rx * 2 * u, ry * 2 * u)
            )
            drawOval(
                color = AnimalCheekPink,
                topLeft = p(rightX - rx, cy - ry),
                size = Size(rx * 2 * u, ry * 2 * u)
            )
        }

        fun drawWMouth(cx: Float = 50f, cy: Float = 64f, spread: Float = 6.5f) {
            val stroke = Stroke(width = 2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val m = Path().apply {
                moveTo(ox + (cx - spread) * u, oy + cy * u)
                quadraticTo(
                    ox + (cx - spread * 0.5f) * u,
                    oy + (cy + 5.2f) * u,
                    ox + cx * u,
                    oy + (cy + 1.2f) * u
                )
                quadraticTo(
                    ox + (cx + spread * 0.5f) * u,
                    oy + (cy + 5.2f) * u,
                    ox + (cx + spread) * u,
                    oy + cy * u
                )
            }
            drawPath(m, AnimalEyeDark, style = stroke)
        }

        when (animal) {
            AnimalStyleId.PANDA -> {
                // Black ears
                drawCircle(AnimalEyeDark, radius = 14f * u, center = p(24f, 26f))
                drawCircle(AnimalEyeDark, radius = 14f * u, center = p(76f, 26f))
                // White face #FFF
                drawCircle(Color.White, radius = 36f * u, center = p(50f, 55f))
                // Tilted black eye patches
                rotate(degrees = -18f, pivot = p(36f, 52f)) {
                    drawOval(
                        color = AnimalEyeDark,
                        topLeft = p(26.5f, 43.5f),
                        size = Size(19f * u, 16.5f * u)
                    )
                }
                rotate(degrees = 18f, pivot = p(64f, 52f)) {
                    drawOval(
                        color = AnimalEyeDark,
                        topLeft = p(54.5f, 43.5f),
                        size = Size(19f * u, 16.5f * u)
                    )
                }
                // Eyes inside patches (white sclera gleam + dark dot + highlight)
                drawCircle(Color.White, radius = 3.2f * u, center = p(37.2f, 50.8f))
                drawCircle(Color.White, radius = 3.2f * u, center = p(62.8f, 50.8f))
                drawCircle(Color.White, radius = 1.4f * u, center = p(34.5f, 54.2f))
                drawCircle(Color.White, radius = 1.4f * u, center = p(65.5f, 54.2f))
                // Soft pink cheeks
                drawCheeks(leftX = 25f, rightX = 75f, cy = 63f, rx = 6.5f, ry = 4.2f)
                // Small black nose + gentle mouth
                drawOval(AnimalEyeDark, topLeft = p(45.5f, 57.5f), size = Size(9f * u, 6f * u))
                drawWMouth(50f, 65.5f, 6f)
            }

            AnimalStyleId.CAT -> {
                val cream = Color(0xFFFBE9D8)
                val orange = Color(0xFFF08A4B)
                val darkEar = Color(0xFF3E3148)
                // Left orange ear
                val leftEar = Path().apply {
                    moveTo(ox + 20f * u, oy + 46f * u)
                    lineTo(ox + 24f * u, oy + 16f * u)
                    lineTo(ox + 44f * u, oy + 32f * u)
                    close()
                }
                drawPath(leftEar, orange)
                // Right dark ear
                val rightEar = Path().apply {
                    moveTo(ox + 80f * u, oy + 46f * u)
                    lineTo(ox + 76f * u, oy + 16f * u)
                    lineTo(ox + 56f * u, oy + 32f * u)
                    close()
                }
                drawPath(rightEar, darkEar)
                // Cream face
                drawOval(cream, topLeft = p(15f, 24f), size = Size(70f * u, 64f * u))
                // Orange forehead patch
                drawOval(orange, topLeft = p(24f, 25f), size = Size(24f * u, 16f * u))
                // Dark spot on right cheek
                drawCircle(darkEar.copy(alpha = 0.85f), radius = 10f * u, center = p(72f, 63f))
                // Eyes + cheeks
                drawCuteEye(37f, 53f)
                drawCuteEye(63f, 53f)
                drawCheeks(25f, 75f, 62f, 6.2f, 4f)
                // Pink triangle nose
                val nose = Path().apply {
                    moveTo(ox + 46.5f * u, oy + 58.5f * u)
                    lineTo(ox + 53.5f * u, oy + 58.5f * u)
                    lineTo(ox + 50f * u, oy + 63f * u)
                    close()
                }
                drawPath(nose, Color(0xFFFF8CA1))
                // "w" mouth
                drawWMouth(50f, 64.5f, 7f)
            }

            AnimalStyleId.BUNNY -> {
                val pinkInner = Color(0xFFFFC2D1)
                // Tall white ears with pink inner
                drawOval(Color.White, topLeft = p(26f, 6f), size = Size(18f * u, 42f * u))
                drawOval(Color.White, topLeft = p(56f, 6f), size = Size(18f * u, 42f * u))
                drawOval(pinkInner, topLeft = p(30.5f, 12f), size = Size(9f * u, 28f * u))
                drawOval(pinkInner, topLeft = p(60.5f, 12f), size = Size(9f * u, 28f * u))
                // White face
                drawOval(Color.White, topLeft = p(16f, 32f), size = Size(68f * u, 58f * u))
                // Eyes & pink cheeks
                drawCuteEye(37f, 57f)
                drawCuteEye(63f, 57f)
                drawCheeks(26f, 74f, 65f, 7f, 4.5f)
                // Tiny pink nose + mouth
                drawOval(Color(0xFFFF8AA6), topLeft = p(46.5f, 61f), size = Size(7f * u, 4.8f * u))
                drawWMouth(50f, 67.5f, 5.5f)
            }

            AnimalStyleId.SHIBA -> {
                val tan = Color(0xFFF0B36C)
                val muzzle = Color(0xFFFFF6E8)
                // Pointed tan ears
                val lEar = Path().apply {
                    moveTo(ox + 18f * u, oy + 46f * u)
                    lineTo(ox + 22f * u, oy + 15f * u)
                    lineTo(ox + 43f * u, oy + 31f * u)
                    close()
                }
                val rEar = Path().apply {
                    moveTo(ox + 82f * u, oy + 46f * u)
                    lineTo(ox + 78f * u, oy + 15f * u)
                    lineTo(ox + 57f * u, oy + 31f * u)
                    close()
                }
                drawPath(lEar, tan)
                drawPath(rEar, tan)
                // Tan head
                drawOval(tan, topLeft = p(14f, 24f), size = Size(72f * u, 65f * u))
                // Cream muzzle & brows
                drawOval(muzzle, topLeft = p(23f, 52f), size = Size(54f * u, 36f * u))
                drawOval(muzzle, topLeft = p(33f, 41f), size = Size(9f * u, 5f * u))
                drawOval(muzzle, topLeft = p(58f, 41f), size = Size(9f * u, 5f * u))
                // Eyes & cheeks
                drawCuteEye(36.5f, 53f)
                drawCuteEye(63.5f, 53f)
                drawCheeks(25f, 75f, 62f, 6.5f, 4f)
                // Nose & open smiling mouth with pink tongue
                drawOval(AnimalEyeDark, topLeft = p(45.5f, 57.5f), size = Size(9f * u, 5.8f * u))
                val smileMouth = Path().apply {
                    moveTo(ox + 42f * u, oy + 66f * u)
                    quadraticTo(ox + 50f * u, oy + 78f * u, ox + 58f * u, oy + 66f * u)
                    close()
                }
                drawPath(smileMouth, AnimalEyeDark)
                drawOval(Color(0xFFFF8AA0), topLeft = p(46f, 69f), size = Size(8f * u, 6.5f * u))
            }

            AnimalStyleId.FOX -> {
                val orange = Color(0xFFEE7D2D)
                // Tall pointed ears
                val lEar = Path().apply {
                    moveTo(ox + 18f * u, oy + 48f * u)
                    lineTo(ox + 22f * u, oy + 12f * u)
                    lineTo(ox + 45f * u, oy + 32f * u)
                    close()
                }
                val rEar = Path().apply {
                    moveTo(ox + 82f * u, oy + 48f * u)
                    lineTo(ox + 78f * u, oy + 12f * u)
                    lineTo(ox + 55f * u, oy + 32f * u)
                    close()
                }
                drawPath(lEar, orange)
                drawPath(rEar, orange)
                // Inner ear cream triangles
                val lInner = Path().apply {
                    moveTo(ox + 23f * u, oy + 42f * u)
                    lineTo(ox + 25f * u, oy + 21f * u)
                    lineTo(ox + 38f * u, oy + 33f * u)
                    close()
                }
                val rInner = Path().apply {
                    moveTo(ox + 77f * u, oy + 42f * u)
                    lineTo(ox + 75f * u, oy + 21f * u)
                    lineTo(ox + 62f * u, oy + 33f * u)
                    close()
                }
                drawPath(lInner, Color(0xFFFFF4E8))
                drawPath(rInner, Color(0xFFFFF4E8))
                // Orange head
                drawOval(orange, topLeft = p(14f, 25f), size = Size(72f * u, 62f * u))
                // White lower face sweeping down to chin
                val lowerFace = Path().apply {
                    moveTo(ox + 16f * u, oy + 62f * u)
                    quadraticTo(ox + 34f * u, oy + 55f * u, ox + 50f * u, oy + 66f * u)
                    quadraticTo(ox + 66f * u, oy + 55f * u, ox + 84f * u, oy + 62f * u)
                    quadraticTo(ox + 76f * u, oy + 88f * u, ox + 50f * u, oy + 88f * u)
                    quadraticTo(ox + 24f * u, oy + 88f * u, ox + 16f * u, oy + 62f * u)
                    close()
                }
                drawPath(lowerFace, Color.White)
                drawCuteEye(36.5f, 52f)
                drawCuteEye(63.5f, 52f)
                drawCheeks(25f, 75f, 64f, 6.2f, 4f)
                // Small dark nose
                drawOval(AnimalEyeDark, topLeft = p(46f, 62f), size = Size(8f * u, 5.5f * u))
                drawWMouth(50f, 69f, 5.5f)
            }

            AnimalStyleId.KOALA -> {
                val greyFace = Color(0xFFC3CAD6)
                val earGrey = Color(0xFFAAB2BF)
                val earInner = Color(0xFFE7ECF3)
                // Big round ears
                drawCircle(earGrey, radius = 19f * u, center = p(20f, 46f))
                drawCircle(earGrey, radius = 19f * u, center = p(80f, 46f))
                drawCircle(earInner, radius = 11f * u, center = p(21f, 47f))
                drawCircle(earInner, radius = 11f * u, center = p(79f, 47f))
                // Grey face
                drawOval(greyFace, topLeft = p(18f, 22f), size = Size(64f * u, 64f * u))
                drawCuteEye(36f, 50f)
                drawCuteEye(64f, 50f)
                drawCheeks(27f, 73f, 61f, 6.4f, 4.2f)
                // Large dark oval nose
                drawOval(AnimalEyeDark, topLeft = p(42.5f, 51f), size = Size(15f * u, 19f * u))
                // Gentle smile under nose
                val smile = Path().apply {
                    moveTo(ox + 45f * u, oy + 74f * u)
                    quadraticTo(ox + 50f * u, oy + 78f * u, ox + 55f * u, oy + 74f * u)
                }
                drawPath(smile, AnimalEyeDark, style = Stroke(2.2f * u, cap = StrokeCap.Round))
            }

            AnimalStyleId.PENGUIN -> {
                val navy = Color(0xFF2F3A56)
                val beak = Color(0xFFFFA726)
                // Navy head
                drawCircle(navy, radius = 38f * u, center = p(50f, 52f))
                // White face patch (heart/twin arch)
                drawCircle(Color.White, radius = 20f * u, center = p(38f, 55f))
                drawCircle(Color.White, radius = 20f * u, center = p(62f, 55f))
                drawOval(Color.White, topLeft = p(22f, 44f), size = Size(56f * u, 42f * u))
                drawCuteEye(36.5f, 52f)
                drawCuteEye(63.5f, 52f)
                drawCheeks(25f, 75f, 61f, 6.5f, 4.2f)
                // Orange beak
                val beakPath = Path().apply {
                    moveTo(ox + 42.5f * u, oy + 58.5f * u)
                    quadraticTo(ox + 50f * u, oy + 54.5f * u, ox + 57.5f * u, oy + 58.5f * u)
                    quadraticTo(ox + 50f * u, oy + 70f * u, ox + 42.5f * u, oy + 58.5f * u)
                    close()
                }
                drawPath(beakPath, beak)
            }

            AnimalStyleId.TIGER -> {
                val gold = Color(0xFFF5A623)
                val cream = Color(0xFFFFF4DC)
                // Round ears with cream inner
                drawCircle(gold, radius = 13f * u, center = p(24f, 27f))
                drawCircle(gold, radius = 13f * u, center = p(76f, 27f))
                drawCircle(cream, radius = 7f * u, center = p(24f, 27f))
                drawCircle(cream, radius = 7f * u, center = p(76f, 27f))
                // Golden face
                drawOval(gold, topLeft = p(14f, 22f), size = Size(72f * u, 66f * u))
                // Cream muzzle
                drawOval(cream, topLeft = p(30f, 57f), size = Size(40f * u, 26f * u))
                // Dark stripes on forehead & cheeks
                val stripeStroke = Stroke(width = 3.8f * u, cap = StrokeCap.Round)
                drawLine(AnimalEyeDark, p(50f, 24f), p(50f, 35f), 4f * u, StrokeCap.Round)
                drawLine(AnimalEyeDark, p(41f, 26f), p(43f, 34f), 3.4f * u, StrokeCap.Round)
                drawLine(AnimalEyeDark, p(59f, 26f), p(57f, 34f), 3.4f * u, StrokeCap.Round)
                // Cheek stripes
                drawLine(AnimalEyeDark, p(16f, 52f), p(25f, 54f), 3.5f * u, StrokeCap.Round)
                drawLine(AnimalEyeDark, p(16f, 61f), p(25f, 61f), 3.5f * u, StrokeCap.Round)
                drawLine(AnimalEyeDark, p(84f, 52f), p(75f, 54f), 3.5f * u, StrokeCap.Round)
                drawLine(AnimalEyeDark, p(84f, 61f), p(75f, 61f), 3.5f * u, StrokeCap.Round)
                // Eyes, cheeks, nose & w-mouth
                drawCuteEye(37f, 50f)
                drawCuteEye(63f, 50f)
                drawCheeks(27f, 73f, 63f, 5.5f, 3.6f)
                val nose = Path().apply {
                    moveTo(ox + 45f * u, oy + 59f * u)
                    lineTo(ox + 55f * u, oy + 59f * u)
                    lineTo(ox + 50f * u, oy + 65f * u)
                    close()
                }
                drawPath(nose, AnimalEyeDark)
                drawWMouth(50f, 67f, 6.5f)
            }

            AnimalStyleId.FROG -> {
                val green = Color(0xFF7CCF7A)
                // Two bulging eye bumps on top with white sclera
                drawCircle(green, radius = 15.5f * u, center = p(31f, 32f))
                drawCircle(green, radius = 15.5f * u, center = p(69f, 32f))
                drawCircle(Color.White, radius = 10f * u, center = p(31f, 32f))
                drawCircle(Color.White, radius = 10f * u, center = p(69f, 32f))
                // Wide green face
                drawOval(green, topLeft = p(11f, 33f), size = Size(78f * u, 54f * u))
                // Eyes on top bumps
                drawCuteEye(31f, 32f, 5.2f)
                drawCuteEye(69f, 32f, 5.2f)
                // Cheeks
                drawCheeks(24f, 76f, 62f, 7.5f, 4.8f)
                // Wide curved smile
                val wideSmile = Path().apply {
                    moveTo(ox + 32f * u, oy + 59f * u)
                    quadraticTo(ox + 50f * u, oy + 76f * u, ox + 68f * u, oy + 59f * u)
                }
                drawPath(wideSmile, AnimalEyeDark, style = Stroke(3f * u, cap = StrokeCap.Round))
            }

            AnimalStyleId.PIGGY -> {
                val pink = Color(0xFFF8B9C9)
                val snoutPink = Color(0xFFF48AA5)
                // Triangular pink ears
                val lEar = Path().apply {
                    moveTo(ox + 18f * u, oy + 44f * u)
                    lineTo(ox + 21f * u, oy + 18f * u)
                    lineTo(ox + 42f * u, oy + 31f * u)
                    close()
                }
                val rEar = Path().apply {
                    moveTo(ox + 82f * u, oy + 44f * u)
                    lineTo(ox + 79f * u, oy + 18f * u)
                    lineTo(ox + 58f * u, oy + 31f * u)
                    close()
                }
                drawPath(lEar, snoutPink)
                drawPath(rEar, snoutPink)
                // Pink face
                drawCircle(pink, radius = 36f * u, center = p(50f, 54f))
                drawCuteEye(36f, 48f)
                drawCuteEye(64f, 48f)
                drawCheeks(24f, 76f, 61f, 6.8f, 4.4f)
                // Darker pink snout with two nostrils
                drawOval(snoutPink, topLeft = p(36f, 54f), size = Size(28f * u, 19f * u))
                drawOval(AnimalEyeDark, topLeft = p(42.5f, 60f), size = Size(4.2f * u, 6.5f * u))
                drawOval(AnimalEyeDark, topLeft = p(53.3f, 60f), size = Size(4.2f * u, 6.5f * u))
                // Sweet smile under snout
                val smile = Path().apply {
                    moveTo(ox + 44f * u, oy + 76f * u)
                    quadraticTo(ox + 50f * u, oy + 81f * u, ox + 56f * u, oy + 76f * u)
                }
                drawPath(smile, AnimalEyeDark, style = Stroke(2.2f * u, cap = StrokeCap.Round))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. AnimalStyleBackground (Clean 500ms cross-fade, zero watermarks/patterns)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimalStyleBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalAnimalStyle.current
    val reducedMotion = rememberReducedMotion()
    val fadeMs = if (reducedMotion) 200 else 500

    val startColor by animateColorAsState(
        targetValue = tokens.bgColors.first(),
        animationSpec = tween(fadeMs),
        label = "animalBgStart"
    )
    val midColor by animateColorAsState(
        targetValue = tokens.bgColors.getOrElse(1) { tokens.bgColors.first() },
        animationSpec = tween(fadeMs),
        label = "animalBgMid"
    )
    val endColor by animateColorAsState(
        targetValue = tokens.bgColors.last(),
        animationSpec = tween(fadeMs),
        label = "animalBgEnd"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val rad = tokens.bgAngleDegrees * (PI / 180.0)
                val dx = cos(rad).toFloat()
                val dy = sin(rad).toFloat()
                val cx = size.width / 2f
                val cy = size.height / 2f
                val halfDiag = kotlin.math.hypot(size.width, size.height) / 2f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(startColor, midColor, endColor),
                        start = Offset(cx - dx * halfDiag, cy - dy * halfDiag),
                        end = Offset(cx + dx * halfDiag, cy + dy * halfDiag)
                    )
                )
            },
        content = content
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. AnimalStaggerBlock (10 distinct page entrance animations, 60ms stagger)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimalStaggerBlock(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalAnimalStyle.current
    val replayTrigger = LocalAnimalReplayTrigger.current
    val reducedMotion = rememberReducedMotion()
    val density = LocalDensity.current

    val progress = remember { Animatable(1f) }

    LaunchedEffect(tokens.id, replayTrigger) {
        progress.snapTo(0f)
        if (!reducedMotion) {
            delay((index.coerceIn(0, 8)) * 60L)
        }
        val duration = when {
            reducedMotion -> 200
            tokens.entranceType == AnimalPageEntranceType.FADE_UP_14 -> 600
            tokens.entranceType == AnimalPageEntranceType.SLIDE_RIGHT_BLUR -> 500
            tokens.entranceType == AnimalPageEntranceType.POP_SCALE -> 550
            tokens.entranceType == AnimalPageEntranceType.STEPPED_SNAP -> 400
            tokens.entranceType == AnimalPageEntranceType.FAST_DASH_SKEW -> 350
            tokens.entranceType == AnimalPageEntranceType.TOP_DOWN_REVEAL -> 680
            tokens.entranceType == AnimalPageEntranceType.RISE_TILT -> 600
            tokens.entranceType == AnimalPageEntranceType.SLAM_SCALE -> 400
            tokens.entranceType == AnimalPageEntranceType.BOUNCING_DROP -> 600
            tokens.entranceType == AnimalPageEntranceType.SWIRL_IN -> 550
            else -> 500
        }
        val easing = when (tokens.entranceType) {
            AnimalPageEntranceType.POP_SCALE -> CubicBezierEasing(0.34f, 1.42f, 0.64f, 1f)
            AnimalPageEntranceType.FAST_DASH_SKEW -> CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
            AnimalPageEntranceType.SLAM_SCALE -> CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            else -> FastOutSlowInEasing
        }
        progress.animateTo(1f, animationSpec = tween(durationMillis = duration, easing = easing))
    }

    val t = progress.value
    val clipRevealModifier = if (!reducedMotion && tokens.entranceType == AnimalPageEntranceType.TOP_DOWN_REVEAL && t < 0.999f) {
        Modifier.drawWithContent {
            clipRect(bottom = size.height * t.coerceIn(0f, 1f)) {
                this@drawWithContent.drawContent()
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(clipRevealModifier)
            .graphicsLayer {
                if (reducedMotion) {
                    alpha = t.coerceIn(0f, 1f)
                    return@graphicsLayer
                }
                val inv = 1f - t
                when (tokens.entranceType) {
                    AnimalPageEntranceType.FADE_UP_14 -> {
                        alpha = t.coerceIn(0f, 1f)
                        translationY = with(density) { (14f * inv).dp.toPx() }
                    }

                    AnimalPageEntranceType.SLIDE_RIGHT_BLUR -> {
                        alpha = t.coerceIn(0f, 1f)
                        translationX = with(density) { (36f * inv).dp.toPx() }
                    }

                    AnimalPageEntranceType.POP_SCALE -> {
                        alpha = (t * 1.4f).coerceIn(0f, 1f)
                        val s = 0.85f + 0.15f * t
                        scaleX = s
                        scaleY = s
                    }

                    AnimalPageEntranceType.STEPPED_SNAP -> {
                        // Quantize to 4 discrete steps
                        val stepped = kotlin.math.floor(t * 4f) / 4f
                        val effective = if (t >= 0.99f) 1f else stepped
                        alpha = if (t > 0.02f) 1f else 0f
                        translationX = with(density) { (-24f * (1f - effective)).dp.toPx() }
                    }

                    AnimalPageEntranceType.FAST_DASH_SKEW -> {
                        alpha = t.coerceIn(0f, 1f)
                        translationX = with(density) { (-50f * inv).dp.toPx() }
                        rotationZ = -2.2f * inv
                    }

                    AnimalPageEntranceType.TOP_DOWN_REVEAL -> {
                        alpha = (0.35f + 0.65f * t).coerceIn(0f, 1f)
                    }

                    AnimalPageEntranceType.RISE_TILT -> {
                        alpha = t.coerceIn(0f, 1f)
                        translationY = with(density) { (38f * inv).dp.toPx() }
                        rotationZ = 2.0f * inv
                    }

                    AnimalPageEntranceType.SLAM_SCALE -> {
                        alpha = (t * 2f).coerceIn(0f, 1f)
                        val s = when {
                            t < 0.7f -> 1.16f - (t / 0.7f) * 0.19f
                            else -> 0.97f + ((t - 0.7f) / 0.3f) * 0.03f
                        }
                        scaleX = s
                        scaleY = s
                    }

                    AnimalPageEntranceType.BOUNCING_DROP -> {
                        alpha = (t * 2f).coerceIn(0f, 1f)
                        val dyDp = when {
                            t < 0.55f -> -36f + (t / 0.55f) * 44f
                            t < 0.80f -> 8f - ((t - 0.55f) / 0.25f) * 12f
                            else -> -4f + ((t - 0.80f) / 0.20f) * 4f
                        }
                        translationY = with(density) { dyDp.dp.toPx() }
                    }

                    AnimalPageEntranceType.SWIRL_IN -> {
                        alpha = t.coerceIn(0f, 1f)
                        rotationZ = -4f * inv
                        val s = 0.88f + 0.12f * t
                        scaleX = s
                        scaleY = s
                    }
                }
            }
    ) {
        content()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. AnimalStyleCard (Applies per-style radius, border, shadow, glass & tap)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimalStyleCard(
    modifier: Modifier = Modifier,
    backgroundOverride: Color? = null,
    gradientOverride: Brush? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalAnimalStyle.current
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current

    val shape = RoundedCornerShape(tokens.cardRadius)
    val animatedCardBg by animateColorAsState(
        targetValue = backgroundOverride ?: tokens.cardColor,
        animationSpec = tween(if (reducedMotion) 200 else 500),
        label = "animalCardBg"
    )
    val animatedBorder by animateColorAsState(
        targetValue = tokens.borderColor,
        animationSpec = tween(if (reducedMotion) 200 else 500),
        label = "animalCardBorder"
    )

    val pressAmount by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !reducedMotion) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "animalCardPress"
    )

    val tapTransform = Modifier.graphicsLayer {
        if (pressAmount <= 0.001f) return@graphicsLayer
        when (tokens.tapFeedbackType) {
            AnimalTapFeedbackType.SCALE_97 -> {
                val s = 1f - 0.03f * pressAmount
                scaleX = s; scaleY = s
            }
            AnimalTapFeedbackType.SCALE_93 -> {
                val s = 1f - 0.07f * pressAmount
                scaleX = s; scaleY = s
            }
            AnimalTapFeedbackType.SCALE_96 -> {
                val s = 1f - 0.04f * pressAmount
                scaleX = s; scaleY = s
            }
            AnimalTapFeedbackType.SCALE_99 -> {
                val s = 1f - 0.01f * pressAmount
                scaleX = s; scaleY = s
            }
            AnimalTapFeedbackType.SCALE_94 -> {
                val s = 1f - 0.06f * pressAmount
                scaleX = s; scaleY = s
            }
            AnimalTapFeedbackType.PRESS_SHADOW_3 -> {
                val px = with(density) { (3f * pressAmount).dp.toPx() }
                translationX = px; translationY = px
            }
            AnimalTapFeedbackType.PRESS_SHADOW_4 -> {
                val px = with(density) { (4f * pressAmount).dp.toPx() }
                translationX = px; translationY = px
            }
            AnimalTapFeedbackType.DROP_Y_4 -> {
                translationY = with(density) { (4f * pressAmount).dp.toPx() }
            }
        }
    }

    val shadowOffsetDraw = when (tokens.shadowType) {
        AnimalShadowType.HARD_OFFSET, AnimalShadowType.STICKER_BOTTOM -> {
            Modifier.drawBehind {
                val radPx = tokens.cardRadius.toPx()
                val ox = tokens.shadowOffsetX.toPx()
                val oy = tokens.shadowOffsetY.toPx()
                drawRoundRect(
                    color = tokens.shadowColor,
                    topLeft = Offset(ox, oy),
                    size = size,
                    cornerRadius = CornerRadius(radPx, radPx)
                )
            }
        }
        AnimalShadowType.SOFT_GLOW -> {
            Modifier.shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = tokens.shadowColor,
                spotColor = tokens.shadowColor
            )
        }
        AnimalShadowType.NONE -> Modifier
    }

    val extraBottomPad = when (tokens.shadowType) {
        AnimalShadowType.HARD_OFFSET, AnimalShadowType.STICKER_BOTTOM -> tokens.shadowOffsetY
        else -> 0.dp
    }
    val extraEndPad = if (tokens.shadowType == AnimalShadowType.HARD_OFFSET) tokens.shadowOffsetX else 0.dp

    Box(
        modifier = modifier
            .padding(end = extraEndPad, bottom = extraBottomPad)
            .then(shadowOffsetDraw)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(tapTransform)
                .clip(shape)
                .then(
                    if (gradientOverride != null) {
                        Modifier.background(gradientOverride)
                    } else {
                        Modifier.background(animatedCardBg)
                    }
                )
                .then(
                    if (tokens.cardUsesGlassSheen && gradientOverride == null) {
                        Modifier.background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.34f),
                                    Color.White.copy(alpha = 0.06f)
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (tokens.borderWidth > 0.dp) {
                        Modifier.border(tokens.borderWidth, animatedBorder, shape)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                ),
            content = content
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. AnimalMascotBanner (Top of all 5 screens; Bubble / Flat / Hero variants)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimalMascotBanner(
    tab: AppTab,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val tokens = LocalAnimalStyle.current
    val speechLine = when (tab) {
        AppTab.HOME -> tokens.homeSpeechLine
        AppTab.ACTIVITY -> "Pick a workout, I will cheer for you!"
        AppTab.MAP -> "Follow me, I know the way!"
        AppTab.PROGRESS -> "Look how far we came together!"
        AppTab.PROFILE -> "Pick your buddy. The whole app changes with it."
    }
    val frameSize = if (compact) 74.dp else 96.dp
    val faceSize = if (compact) 60.dp else 80.dp

    when (tokens.bannerType) {
        AnimalBannerType.BUBBLE, AnimalBannerType.BUBBLE_GLASS -> {
            val isGlass = tokens.bannerType == AnimalBannerType.BUBBLE_GLASS
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("animal_mascot_banner_${tab.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(frameSize)
                        .clip(RoundedCornerShape(tokens.mascotFrameRadius))
                        .background(tokens.tintColor)
                        .then(
                            if (tokens.borderWidth > 0.dp) {
                                Modifier.border(
                                    tokens.borderWidth,
                                    tokens.borderColor,
                                    RoundedCornerShape(tokens.mascotFrameRadius)
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimalVectorFace(
                        animal = tokens.id,
                        modifier = Modifier.size(faceSize)
                    )
                }

                // Speech bubble with small tail pointing left
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    val bubbleBg = if (isGlass) Color.White.copy(alpha = 0.62f) else tokens.cardColor
                    val bubbleShape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomEnd = 18.dp,
                        bottomStart = 6.dp
                    )
                    Surface(
                        shape = bubbleShape,
                        color = bubbleBg,
                        border = if (tokens.borderWidth > 0.dp) {
                            BorderStroke(tokens.borderWidth, tokens.borderColor)
                        } else {
                            BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.18f))
                        },
                        shadowElevation = if (tokens.shadowType == AnimalShadowType.SOFT_GLOW) 4.dp else 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 13.dp)
                        ) {
                            Text(
                                text = "${tokens.id.displayName}  ·  ${tokens.styleName}".uppercase(),
                                color = tokens.accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp,
                                fontFamily = tokens.bodyFont,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = speechLine,
                                color = tokens.textColor,
                                fontSize = if (compact) 13.sp else 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = tokens.headingFont,
                                lineHeight = if (compact) 18.sp else 21.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        AnimalBannerType.FLAT -> {
            AnimalStyleCard(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("animal_mascot_banner_${tab.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(frameSize - 10.dp)
                            .clip(RoundedCornerShape(tokens.mascotFrameRadius))
                            .background(tokens.tintColor)
                            .then(
                                if (tokens.borderWidth > 0.dp) {
                                    Modifier.border(
                                        tokens.borderWidth,
                                        tokens.borderColor,
                                        RoundedCornerShape(tokens.mascotFrameRadius)
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalVectorFace(
                            animal = tokens.id,
                            modifier = Modifier.size(faceSize - 8.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tokens.id.displayName}  ·  ${tokens.styleName}".uppercase(),
                            color = tokens.accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (tokens.uppercaseHeadings) speechLine.uppercase() else speechLine,
                            color = tokens.textColor,
                            fontSize = if (compact) 13.sp else 15.sp,
                            fontWeight = tokens.headingWeight,
                            fontFamily = tokens.headingFont,
                            lineHeight = if (compact) 18.sp else 21.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        AnimalBannerType.HERO -> {
            AnimalStyleCard(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("animal_mascot_banner_${tab.name.lowercase()}"),
                backgroundOverride = tokens.accentColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = if (compact) 10.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tokens.id.displayName}  ·  ${tokens.styleName}".uppercase(),
                            color = Color.White.copy(alpha = 0.84f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (tokens.uppercaseHeadings) speechLine.uppercase() else speechLine,
                            color = Color.White,
                            fontSize = if (compact) 14.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.headingFont,
                            lineHeight = if (compact) 19.sp else 22.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(frameSize - 8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimalVectorFace(
                            animal = tokens.id,
                            modifier = Modifier.size(faceSize - 10.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. 5x2 Animal Companion Sticker Picker Grid (Profile & Settings)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun AnimalStylePickerGrid(
    selectedAnimal: AnimalStyleId,
    onSelectAnimal: (AnimalStyleId) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAnimalStyle.current
    val animals = AnimalStyleId.entries
    val rows = animals.chunked(5)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { animal ->
                    val isSelected = animal == selectedAnimal
                    val liftDp by animateDpAsState(
                        targetValue = if (isSelected) (-3).dp else 0.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "pickerLift_${animal.id}"
                    )
                    val animalTokens = animal.tokens

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .offset(y = liftDp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) tokens.accentColor.copy(alpha = 0.14f)
                                else tokens.tintColor.copy(alpha = 0.32f)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) tokens.accentColor else tokens.borderColor.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .semantics {
                                contentDescription = "${animal.displayName}, ${animal.styleTitle} theme"
                                role = Role.RadioButton
                                selected = isSelected
                            }
                            .clickable { onSelectAnimal(animal) }
                            .padding(vertical = 8.dp, horizontal = 3.dp)
                            .testTag("animal_picker_${animal.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(animalTokens.tintColor)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) animalTokens.accentColor else Color.White.copy(alpha = 0.7f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimalVectorFace(
                                animal = animal,
                                modifier = Modifier.size(38.dp),
                                animateIdle = isSelected
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = animalTokens.shortName,
                            color = if (isSelected) tokens.accentColor else tokens.textColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = tokens.bodyFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // One-line trait of the selected animal
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tokens.tintColor.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("animal_selected_trait_line")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AstraLineIcon(
                    icon = AstraIconType.SPARK,
                    tint = tokens.accentColor,
                    size = 16.dp,
                    strokeWidth = 2.dp
                )
                Text(
                    text = "${selectedAnimal.tokens.styleName}: ${selectedAnimal.tokens.traitLine}",
                    color = tokens.textColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = tokens.bodyFont,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
