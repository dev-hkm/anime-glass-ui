package com.hkm.glassui.theme

import android.provider.Settings
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Shared Apple Motion token system:
 * Instant lift-off, long feather settle, velocity-continuous springs, zero-jank GPU transforms.
 */
object AppMotion {
    val AppleSheet = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val AppleSilk = CubicBezierEasing(0.28f, 0.11f, 0.14f, 1f)
    val AppleEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val AppleEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    const val Screen = 380
    const val ScreenPop = 320
    const val Tab = 200
    const val Sheet = 420
    const val Content = 320
    const val Fast = 220
    const val Micro = 180

    fun <T> navigationSpring() = spring<T>(dampingRatio = 0.92f, stiffness = 190f)
    fun <T> fluidSpring() = spring<T>(dampingRatio = 0.90f, stiffness = 185f)
    fun <T> layoutSpring() = spring<T>(dampingRatio = 0.90f, stiffness = 195f)
    fun <T> gentleSpring() = spring<T>(dampingRatio = 0.94f, stiffness = 165f)
    fun <T> snappySpring() = spring<T>(dampingRatio = 0.84f, stiffness = 270f)
    fun <T> pressDownSpring() = spring<T>(dampingRatio = 0.84f, stiffness = 400f)
    fun <T> pressReleaseSpring() = spring<T>(dampingRatio = 0.66f, stiffness = 250f)

    fun tabTransform(direction: Int = 0): ContentTransform {
        val slideOffset = if (direction == 0) 0.018f else (direction * 0.045f)
        val enter = fadeIn(tween(Tab, easing = AppleSilk)) +
            if (direction == 0) {
                slideInVertically(tween(Tab, easing = AppleSheet)) { (it * slideOffset).toInt() }
            } else {
                androidx.compose.animation.slideInHorizontally(tween(Tab, easing = AppleSheet)) { (it * slideOffset).toInt() }
            }
        val exit = fadeOut(tween(Micro, easing = AppleEase))
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = 1f,
            sizeTransform = null
        )
    }

    /**
     * Zero-flicker, zero-lag iOS UINavigationController push/pop transform:
     * - `sizeTransform = null` disables default SizeTransform clipping to 0x0 on pop!
     * - Full-opacity horizontal glide with explicit z-index ordering so the
     *   entering screen ALWAYS covers on push and the exiting screen ALWAYS
     *   glides smoothly off the right edge on pop.
     */
    fun overlayPushPopTransform(isPop: Boolean = false): ContentTransform {
        val enter = if (!isPop) {
            androidx.compose.animation.slideInHorizontally(
                animationSpec = tween(Screen, easing = AppleSheet)
            ) { fullWidth -> fullWidth }
        } else {
            androidx.compose.animation.slideInHorizontally(
                animationSpec = tween(ScreenPop, easing = AppleSheet)
            ) { fullWidth -> -(fullWidth * 0.20f).toInt() }
        }
        val exit = if (!isPop) {
            androidx.compose.animation.slideOutHorizontally(
                animationSpec = tween(Screen, easing = AppleSheet)
            ) { fullWidth -> -(fullWidth * 0.20f).toInt() }
        } else {
            androidx.compose.animation.slideOutHorizontally(
                animationSpec = tween(ScreenPop, easing = AppleSheet)
            ) { fullWidth -> fullWidth }
        }
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = if (!isPop) 2f else -1f,
            sizeTransform = null
        )
    }

    fun overlayPopToRootTransform(): ContentTransform {
        val enter = EnterTransition.None
        val exit = androidx.compose.animation.slideOutHorizontally(
            animationSpec = tween(ScreenPop, easing = AppleSheet)
        ) { fullWidth -> fullWidth }
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = -1f,
            sizeTransform = null
        )
    }

    fun stateCrossDissolve(): ContentTransform {
        val enter = fadeIn(tween(Content, easing = AppleSilk))
        val exit = fadeOut(tween(Fast, easing = AppleEase))
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            sizeTransform = null
        )
    }

    fun softCrossDissolve(): ContentTransform =
        fadeIn(tween(Content, easing = AppleSilk)) togetherWith
            fadeOut(tween(Fast, easing = AppleEase))

    val softExpandEnter: EnterTransition =
        expandVertically(tween(320, easing = AppleSheet)) + fadeIn(tween(280, easing = AppleSilk))

    val softExpandExit: ExitTransition =
        shrinkVertically(tween(220, easing = AppleSilk)) + fadeOut(tween(160, easing = AppleEase))

    val floatingBarEnter: EnterTransition =
        slideInVertically(tween(Sheet, easing = AppleSheet)) { it / 2 } +
            fadeIn(tween(300, easing = AppleSilk)) +
            scaleIn(tween(Sheet, easing = AppleSheet), initialScale = 0.94f)

    val floatingBarExit: ExitTransition =
        slideOutVertically(tween(280, easing = AppleSilk)) { it / 2 } +
            fadeOut(tween(200, easing = AppleEase)) +
            scaleOut(tween(280, easing = AppleSilk), targetScale = 0.95f)
}

fun projectOffset(velocityPxPerSec: Float, decelerationRate: Float = 0.998f): Float =
    (velocityPxPerSec / 1000f) * decelerationRate / (1f - decelerationRate)

fun rubberBand(overshoot: Float, dimension: Float, constant: Float = 0.55f): Float {
    if (dimension <= 0f) return 0f
    return (overshoot * dimension * constant) / (dimension + constant * abs(overshoot))
}

@Stable
class HeroBoundsRegistry {
    private val rects = mutableStateMapOf<String, Rect>()
    fun record(key: String, rect: Rect) { rects[key] = rect }
    operator fun get(key: String?): Rect? = if (key == null) null else rects[key]
}

val LocalHeroBounds = staticCompositionLocalOf { HeroBoundsRegistry() }
val LocalReduceMotion = staticCompositionLocalOf { false }

fun Modifier.heroSource(key: String, registry: HeroBoundsRegistry): Modifier =
    this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            registry.record(key, coords.boundsInRoot())
        }
    }

fun Modifier.applePressable(
    pressedScale: Float = 0.965f,
    enableHaptic: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val haptics = LocalAppHaptics.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = if (isPressed) AppMotion.pressDownSpring() else AppMotion.pressReleaseSpring(),
        label = "apple_press"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                if (enableHaptic) haptics.tick()
                onClick()
            }
        )
}

fun Modifier.appleEntrance(
    index: Int = 0,
    stepDelayMs: Int = 36,
    translationYFromPx: Float = 16f
): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) return@composed this

    var visible by remember { mutableStateOf(false) }
    val clampedDelay = index.coerceIn(0, 4) * stepDelayMs

    LaunchedEffect(Unit) {
        if (clampedDelay > 0) delay(clampedDelay.toLong())
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0.35f,
        animationSpec = tween(AppMotion.Content, easing = AppMotion.AppleSilk),
        label = "entrance_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else translationYFromPx,
        animationSpec = tween(AppMotion.Content, easing = AppMotion.AppleSheet),
        label = "entrance_ty"
    )

    graphicsLayer {
        this.alpha = alpha
        this.translationY = offsetY
    }
}

@Composable
fun rememberSystemReduceMotion(userOverride: Boolean): Boolean {
    val context = LocalContext.current
    if (userOverride) return true
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun <T> AppleSegmentedControl(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 38.dp
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val outerRadius = 13.dp
    val pad = 3.5.dp
    val innerRadius = outerRadius - pad

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubIndex by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    var prevIndex by remember { mutableIntStateOf(selectedIndex) }
    val movingRight = selectedIndex >= prevIndex

    LaunchedEffect(selectedIndex) {
        prevIndex = selectedIndex
    }

    val targetPos = if (isScrubbing) scrubIndex else selectedIndex.toFloat()

    // Dual-spring asymmetric leading/trailing edges produce unhurried Apple liquid stretch!
    val leftEdge by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = when {
            reduceMotion -> tween(140)
            isScrubbing -> spring(dampingRatio = 0.90f, stiffness = 820f)
            movingRight -> spring(dampingRatio = 0.84f, stiffness = 165f) // trails softly behind
            else -> spring(dampingRatio = 0.80f, stiffness = 370f)        // leads smoothly left
        },
        label = "segment_left_edge"
    )
    val rightEdge by animateFloatAsState(
        targetValue = targetPos + 1f,
        animationSpec = when {
            reduceMotion -> tween(140)
            isScrubbing -> spring(dampingRatio = 0.90f, stiffness = 820f)
            movingRight -> spring(dampingRatio = 0.80f, stiffness = 370f) // leads smoothly right
            else -> spring(dampingRatio = 0.84f, stiffness = 165f)        // trails softly behind
        },
        label = "segment_right_edge"
    )

    val latestOptions by rememberUpdatedState(options)
    val latestSelected by rememberUpdatedState(selected)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val latestOnSelect by rememberUpdatedState(onSelect)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(outerRadius))
            .background(colors.surfaceMuted)
            .border(0.6.dp, colors.borderSubtle, RoundedCornerShape(outerRadius))
            .padding(pad)
            .pointerInput(options.size) {
                if (options.size <= 1) return@pointerInput
                val padPx = with(density) { pad.toPx() }
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isScrubbing = true
                        val usable = size.width.toFloat().coerceAtLeast(1f)
                        val slotW = usable / latestOptions.size.toFloat()
                        val idx = ((offset.x - padPx) / slotW - 0.5f).coerceIn(0f, (latestOptions.size - 1).toFloat())
                        scrubIndex = idx
                        val snapped = idx.roundToInt().coerceIn(0, latestOptions.lastIndex)
                        if (latestOptions[snapped] != latestSelected) {
                            haptics.selection()
                            latestOnSelect(latestOptions[snapped])
                        }
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val usable = size.width.toFloat().coerceAtLeast(1f)
                        val slotW = usable / latestOptions.size.toFloat()
                        val idx = (change.position.x / slotW - 0.5f).coerceIn(0f, (latestOptions.size - 1).toFloat())
                        scrubIndex = idx
                        val snapped = idx.roundToInt().coerceIn(0, latestOptions.lastIndex)
                        if (snapped != latestSelectedIndex) {
                            haptics.selection()
                            latestOnSelect(latestOptions[snapped])
                        }
                    },
                    onDragEnd = { isScrubbing = false },
                    onDragCancel = { isScrubbing = false }
                )
            }
    ) {
        val count = options.size.coerceAtLeast(1)
        val slotWidth = maxWidth / count
        val safeLeft = leftEdge.coerceIn(0f, (count - 1).toFloat())
        val safeRight = rightEdge.coerceIn(safeLeft + 0.72f, count.toFloat())
        val pillX = slotWidth * safeLeft
        val pillW = (slotWidth * (safeRight - safeLeft)).coerceAtLeast(slotWidth * 0.72f)
        val stretchFactor = ((safeRight - safeLeft) - 1f).coerceIn(0f, 0.9f)
        val thumbScaleY by animateFloatAsState(
            targetValue = if (isScrubbing) 0.94f else (1f - stretchFactor * 0.08f).coerceAtLeast(0.91f),
            animationSpec = AppMotion.pressDownSpring(),
            label = "segment_thumb_sy"
        )

        Box(
            modifier = Modifier
                .offset(x = pillX)
                .width(pillW)
                .height(height - pad * 2)
                .graphicsLayer { scaleY = thumbScaleY }
                .shadow(
                    elevation = if (colors.isDark) 5.dp else 4.dp,
                    shape = RoundedCornerShape(innerRadius),
                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.50f else 0.12f),
                    spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.55f else 0.16f)
                )
                .clip(RoundedCornerShape(innerRadius))
                .background(colors.surfaceElevated)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.11f else 0.72f),
                            Color.Transparent
                        )
                    )
                )
                .border(
                    width = 0.7.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.07f),
                    shape = RoundedCornerShape(innerRadius)
                )
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            options.forEach { item ->
                val isSelected = item == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(height - pad * 2)
                        .clip(RoundedCornerShape(innerRadius))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptics.selection()
                                onSelect(item)
                            } else {
                                haptics.tick()
                            }
                        }
                ) {
                    Text(
                        text = label(item),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) colors.ink else colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
