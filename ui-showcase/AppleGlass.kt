package com.hkm.glassui.theme

import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

enum class AppleGlassVariant { Regular, Clear }

/**
 * Tier 3 Adaptive Luminous Apple Glass Surface with Fresnel specular bevel rim
 * and ambient top sheen. Strictly for floating chrome (nav capsules, player HUDs,
 * floating action pills, overlay sheets) â€” never stacked glass-on-glass.
 */
@Composable
fun AppleGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    variant: AppleGlassVariant = AppleGlassVariant.Regular,
    shadowElevation: Dp = 14.dp,
    reduceTransparency: Boolean = rememberReduceTransparency(),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = AppTheme.colors
    val isDark = colors.isDark

    val fillColor = when {
        reduceTransparency -> colors.surfaceElevated.copy(alpha = 0.96f)
        variant == AppleGlassVariant.Clear -> {
            if (isDark) Color(0xFF0A0A0D).copy(alpha = 0.42f)
            else Color(0xFFFFFFFF).copy(alpha = 0.46f)
        }
        else -> colors.glassFill
    }

    val specularBrush = remember(isDark) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = if (isDark) 0.30f else 0.80f),
                0.36f to Color.White.copy(alpha = if (isDark) 0.08f else 0.24f),
                0.72f to Color.Black.copy(alpha = if (isDark) 0.16f else 0.05f),
                1.00f to Color.White.copy(alpha = if (isDark) 0.16f else 0.42f)
            )
        )
    }

    val innerSheen = remember(isDark, variant) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(
                    alpha = when {
                        variant == AppleGlassVariant.Clear -> if (isDark) 0.07f else 0.22f
                        isDark -> 0.09f
                        else -> 0.38f
                    }
                ),
                Color.Transparent
            )
        )
    }

    Box(
        modifier = modifier
            .then(
                if (shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.12f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.60f else 0.18f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(fillColor)
            .background(innerSheen)
            .border(width = 0.8.dp, brush = specularBrush, shape = shape),
        content = content
    )
}

@Composable
fun AppleGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    darkGlass: Boolean = false,
    offset: DpOffset = DpOffset(0.dp, 6.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AppTheme.colors
    val useDark = darkGlass || colors.isDark
    val fillColor = if (useDark) {
        Color(0xFF141418).copy(alpha = 0.92f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.94f)
    }
    val borderBrush = remember(useDark) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color.White.copy(alpha = if (useDark) 0.28f else 0.90f),
                0.45f to Color.White.copy(alpha = if (useDark) 0.08f else 0.25f),
                1.00f to if (useDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f)
            )
        )
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = offset,
        shape = RoundedCornerShape(20.dp),
        containerColor = fillColor,
        tonalElevation = 0.dp,
        shadowElevation = 20.dp,
        border = BorderStroke(0.8.dp, borderBrush),
        modifier = modifier
            .widthIn(min = 196.dp, max = 264.dp)
            .padding(vertical = 2.dp),
        content = content
    )
}

@Composable
fun AppleGlassMenuItem(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    selected: Boolean = false,
    destructive: Boolean = false,
    darkGlass: Boolean = false
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val useDark = darkGlass || colors.isDark
    val fg = when {
        destructive -> colors.statusError
        useDark -> Color(0xFFF5F5F7)
        else -> Color(0xFF111114)
    }
    val iconTint = when {
        destructive -> colors.statusError
        selected -> fg
        useDark -> Color.White.copy(alpha = 0.72f)
        else -> Color.Black.copy(alpha = 0.62f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
                if (selected) {
                    if (useDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.06f)
                } else Color.Transparent
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.tick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(11.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun AppleGlassMenuDivider(darkGlass: Boolean = false) {
    val useDark = darkGlass || AppTheme.colors.isDark
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .height(0.6.dp)
            .background(if (useDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.07f))
    )
}

@Composable
fun rememberReduceTransparency(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Secure.getInt(context.contentResolver, "high_text_contrast_enabled", 0) == 1
        }.getOrDefault(false)
    }
}
