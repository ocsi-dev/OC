package org.ocsigram.lite.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

@Composable
fun StretchOrScrollRow(
    modifier: Modifier = Modifier,
    spacing: Dp = 3.dp,
    horizontalPadding: Dp = 14.dp,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val viewport = constraints.maxWidth
        Layout(
            content = content,
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding),
        ) { measurables, _ ->
            if (measurables.isEmpty()) return@Layout layout(0, 0) {}
            val gap = spacing.roundToPx()
            val natural = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
            val available = viewport - horizontalPadding.roundToPx() * 2 - gap * (measurables.size - 1)
            val extra = (available - natural.sum()).coerceAtLeast(0)
            val widths = natural.mapIndexed { index, width ->
                width + extra / measurables.size + if (index < extra % measurables.size) 1 else 0
            }
            val placeables = measurables.mapIndexed { index, measurable ->
                measurable.measure(Constraints.fixedWidth(widths[index]))
            }
            layout(widths.sum() + gap * (widths.size - 1), placeables.maxOf { it.height }) {
                var x = 0
                placeables.forEach {
                    it.placeRelative(x, 0)
                    x += it.width + gap
                }
            }
        }
    }
}

@Composable
fun OcsiChip(
    text: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    badge: Int = 0,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    showArrow: Boolean = false,
) {
    val outer = CornerSize(50)
    val inner = CornerSize(10.dp)
    val shape = if (selected) {
        CircleShape
    } else {
        RoundedCornerShape(
            topStart = if (isFirst) outer else inner,
            topEnd = if (isLast) outer else inner,
            bottomEnd = if (isLast) outer else inner,
            bottomStart = if (isFirst) outer else inner,
        )
    }
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Surface(
            onClick = onClick,
            modifier = Modifier.height(37.dp),
            shape = shape,
            color = if (selected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                )
                if (badge > 0) {
                    Spacer(Modifier.width(6.dp))
                    Badge { Text(badge.coerceAtMost(999).toString()) }
                }
                if (showArrow) {
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun Modifier.ocsiCard(selected: Boolean = false): Modifier {
    val shape = RoundedCornerShape(20.dp)
    val color = when {
        selected -> MaterialTheme.colorScheme.secondaryContainer
        LocalOcsiDarkTheme.current -> MaterialTheme.colorScheme.surfaceContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    return clip(shape)
        .background(color)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), shape)
}
