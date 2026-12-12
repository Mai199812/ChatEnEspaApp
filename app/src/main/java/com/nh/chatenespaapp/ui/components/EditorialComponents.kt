package com.nh.chatenespaapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.ui.theme.ForestTealDark
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.ui.theme.PastelGoldTile
import com.nh.chatenespaapp.ui.theme.PastelPeachTile
import com.nh.chatenespaapp.ui.theme.PastelSageTile
import com.nh.chatenespaapp.ui.theme.PastelTealTile
import com.nh.chatenespaapp.ui.theme.PastelTerracottaTile
import com.nh.chatenespaapp.ui.theme.Terracotta

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalEditorialPalette.current
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
        ),
        shape = shape,
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.hairline),
        shadowElevation = if (palette.isDark) 2.dp else 4.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun PastelIconTile(
    icon: ImageVector,
    tint: Color,
    backgroundColor: Color,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun CategoryBadge(
    label: String,
    backgroundColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
            maxLines = 1
        )
    }
}

fun categoryIcon(category: ChatCategory): ImageVector = when (category) {
    ChatCategory.PRACTICA -> Icons.Rounded.Forum
    ChatCategory.CAFE -> Icons.Rounded.Coffee
    ChatCategory.VIAJES -> Icons.Rounded.FlightTakeoff
    ChatCategory.CULTURA -> Icons.Rounded.TheaterComedy
    ChatCategory.TRABAJO -> Icons.Rounded.WorkOutline
}

fun categoryTileBg(category: ChatCategory, isDark: Boolean): Color {
    if (isDark) return Color(0xFF26332E)
    return when (category) {
        ChatCategory.PRACTICA -> PastelTealTile
        ChatCategory.CAFE -> PastelPeachTile
        ChatCategory.VIAJES -> PastelGoldTile
        ChatCategory.CULTURA -> PastelTerracottaTile
        ChatCategory.TRABAJO -> PastelSageTile
    }
}

fun categoryIconTint(category: ChatCategory, isDark: Boolean): Color {
    if (isDark) return Color(0xFF9ED4C0)
    return when (category) {
        ChatCategory.PRACTICA -> ForestTealDark
        ChatCategory.CAFE -> Terracotta
        ChatCategory.VIAJES -> Color(0xFF8C6216)
        ChatCategory.CULTURA -> Color(0xFFB34329)
        ChatCategory.TRABAJO -> Color(0xFF2E5B44)
    }
}
