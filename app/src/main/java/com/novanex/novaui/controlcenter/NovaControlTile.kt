package com.novanex.novaui.controlcenter

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.ControlTileSize
import com.novanex.novaui.domain.models.ControlTileType

data class NovaControlTileState(
    val type: ControlTileType,
    val title: String,
    val subtitle: String,
    val isActive: Boolean,
    val isAvailable: Boolean = true
)

@Composable
fun NovaControlTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    isAvailable: Boolean,
    tileSize: ControlTileSize,
    useGlassSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val g = LocalNovaGlass.current
    val shape = RoundedCornerShape(g.innerCornerRadius)
    val targetBg = when {
        isActive && useGlassSurface -> g.accent.copy(alpha = 0.24f)
        isActive -> g.accent.copy(alpha = 0.90f)
        useGlassSurface -> g.glassFillStrong
        g.isDark -> Color(0xFF1F242D)
        else -> Color(0xFFE6ECF5)
    }
    val bgColor by animateColorAsState(targetValue = targetBg, animationSpec = tween(180), label = "tile_bg")
    val borderColor = if (isActive) g.accent.copy(alpha = 0.72f) else g.glassBorder
    val iconBg = when {
        isActive && useGlassSurface -> g.accent
        isActive -> Color.White.copy(alpha = 0.22f)
        else -> g.primaryText.copy(alpha = 0.08f)
    }
    val iconTint = when {
        isActive -> g.onAccent
        !isAvailable -> g.secondaryText.copy(alpha = 0.55f)
        else -> g.primaryText
    }
    val titleColor = when {
        isActive && !useGlassSurface -> g.onAccent
        !isAvailable -> g.secondaryText
        else -> g.primaryText
    }
    val subColor = when {
        isActive && !useGlassSurface -> g.onAccent.copy(alpha = 0.85f)
        else -> g.secondaryText
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tileSize.heightDp.dp)
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(0.75.dp, borderColor), shape)
            .clickable(enabled = isAvailable, onClick = onClick)
            .semantics { contentDescription = "$title, $subtitle" }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (tileSize == ControlTileSize.COMPACT) 34.dp else 38.dp)
                    .clip(CircleShape)
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(if (tileSize == ControlTileSize.COMPACT) 18.dp else 20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = titleColor,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = subColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
