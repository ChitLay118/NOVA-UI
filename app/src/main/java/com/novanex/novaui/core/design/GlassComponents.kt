package com.novanex.novaui.core.design

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.BuiltInWallpaper
import com.novanex.novaui.services.AppDiscoveryService

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    cornerRadius: Dp? = null,
    accentGlow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val g = LocalNovaGlass.current
    val radius = cornerRadius ?: g.cornerRadius
    val shape = RoundedCornerShape(radius)
    val fill = if (strong) g.glassFillStrong else g.glassFill
    val borderColor = if (accentGlow) g.accent.copy(alpha = 0.65f) else g.glassBorder
    val elevation = (g.shadowAlpha * if (strong) 12f else 6f).dp

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (accentGlow) g.accent.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.22f),
                spotColor = if (accentGlow) g.accent.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.28f),
                clip = false
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        fill.copy(alpha = (fill.alpha + 0.05f).coerceAtMost(0.96f)),
                        fill
                    )
                )
            )
            .border(BorderStroke(0.75.dp, borderColor), shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, g.glassHighlight, Color.Transparent)
                    )
                )
                .align(Alignment.TopCenter)
        )
        content()
    }
}

@Composable
fun NovaWallpaperBackground(
    wallpaper: BuiltInWallpaper,
    customBitmap: ImageBitmap?,
    blurIntensity: Float,
    backgroundDim: Float,
    extraBlurDp: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val computedBlurDp = remember(blurIntensity, extraBlurDp) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ((blurIntensity * 10f).dp + extraBlurDp).coerceAtMost(22.dp)
        } else {
            0.dp
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (computedBlurDp > 0.dp) Modifier.blur(computedBlurDp) else Modifier)
            )
        } else {
            ProceduralWallpaperCanvas(
                wallpaper = wallpaper,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (computedBlurDp > 0.dp) Modifier.blur(computedBlurDp * 0.45f) else Modifier)
            )
        }

        if (backgroundDim > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (wallpaper.isDark || customBitmap != null) {
                            Color.Black.copy(alpha = backgroundDim.coerceIn(0f, 0.72f))
                        } else {
                            Color.White.copy(alpha = (backgroundDim * 0.40f).coerceIn(0f, 0.50f))
                        }
                    )
            )
        }
    }
}

@Composable
fun ProceduralWallpaperCanvas(
    wallpaper: BuiltInWallpaper,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = wallpaper.colors
        drawRect(
            brush = Brush.linearGradient(
                colors = c,
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(wallpaper.accentHex).copy(alpha = if (wallpaper.isDark) 0.34f else 0.28f),
                    Color.Transparent
                ),
                center = Offset(w * 0.20f, h * 0.22f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.20f, h * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    c.last().copy(alpha = if (wallpaper.isDark) 0.48f else 0.36f),
                    Color.Transparent
                ),
                center = Offset(w * 0.86f, h * 0.66f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.86f, h * 0.66f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (wallpaper.isDark) 0.05f else 0.28f),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.90f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.52f, h * 0.90f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    packageName: String,
    activityName: String,
    label: String,
    appDiscovery: AppDiscoveryService,
    iconSize: Dp = 54.dp,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    var icon by remember(packageName, activityName) {
        mutableStateOf(appDiscovery.getCachedIcon(packageName, activityName))
    }

    LaunchedEffect(packageName, activityName) {
        if (icon == null) {
            icon = appDiscovery.loadAppIcon(packageName, activityName)
        }
    }

    val iconShape = RoundedCornerShape((iconSize * 0.27f).coerceIn(10.dp, 18.dp))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconSize)
                .shadow(
                    elevation = (g.shadowAlpha * 6f).dp,
                    shape = iconShape,
                    ambientColor = Color.Black.copy(alpha = 0.22f),
                    spotColor = Color.Black.copy(alpha = 0.30f)
                )
                .clip(iconShape)
                .background(if (icon != null) Color.Transparent else g.glassFillStrong)
                .border(
                    width = 0.5.dp,
                    color = g.glassBorder.copy(alpha = g.glassBorder.alpha * 0.8f),
                    shape = iconShape
                )
        ) {
            val loaded = icon
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = label.take(2).uppercase(),
                    color = g.primaryText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = g.primaryText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun GlassActionChip(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selected) g.accent else g.glassFill,
            border = BorderStroke(
                width = 0.75.dp,
                color = if (selected) g.accent else g.glassBorder
            ),
            modifier = Modifier.height(36.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) g.onAccent else g.primaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    color = if (selected) g.onAccent else g.primaryText,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    val g = LocalNovaGlass.current
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = g.primaryText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = g.accent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = valueLabel,
                    color = g.accent,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = g.accent,
                activeTrackColor = g.accent,
                inactiveTrackColor = g.glassBorder
            ),
            modifier = Modifier.fillMaxWidth().height(34.dp)
        )
    }
}

@Composable
fun GlassSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val g = LocalNovaGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = g.primaryText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = g.secondaryText,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = g.onAccent,
                checkedTrackColor = g.accent,
                uncheckedThumbColor = g.secondaryText,
                uncheckedTrackColor = g.glassFillStrong
            )
        )
    }
}

@Composable
fun ExpandableGlassSection(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val g = LocalNovaGlass.current
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    GlassSurface(cornerRadius = g.innerCornerRadius, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(g.accent.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = g.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = g.primaryText,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = g.secondaryText,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = g.secondaryText,
                    modifier = Modifier.size(22.dp)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun CircularGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tinted: Boolean = false,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    Box(modifier = modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (tinted) g.accent else g.glassFill,
            border = BorderStroke(0.75.dp, if (tinted) g.accent else g.glassBorder),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (tinted) g.onAccent else g.primaryText,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(g.accent)
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                    color = g.onAccent,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
