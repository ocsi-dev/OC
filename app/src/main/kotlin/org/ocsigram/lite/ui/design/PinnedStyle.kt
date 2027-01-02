package org.ocsigram.lite.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

enum class PinnedPosition { None, Single, Top, Middle, Bottom }

fun pinnedPosition(isPinned: (Int) -> Boolean, index: Int, size: Int): PinnedPosition {
    if (!isPinned(index)) return PinnedPosition.None
    val prev = index > 0 && isPinned(index - 1)
    val next = index < size - 1 && isPinned(index + 1)
    return when {
        !prev && !next -> PinnedPosition.Single
        !prev -> PinnedPosition.Top
        !next -> PinnedPosition.Bottom
        else -> PinnedPosition.Middle
    }
}

fun PinnedPosition.shape(): RoundedCornerShape {
    val big = 20.dp
    val small = 6.dp
    return when (this) {
        PinnedPosition.Top -> RoundedCornerShape(big, big, small, small)
        PinnedPosition.Middle -> RoundedCornerShape(small)
        PinnedPosition.Bottom -> RoundedCornerShape(small, small, big, big)
        else -> RoundedCornerShape(big)
    }
}

val PinnedPosition.topGap: Dp
    get() = if (this == PinnedPosition.Middle || this == PinnedPosition.Bottom) 1.dp else 2.5.dp

val PinnedPosition.bottomGap: Dp
    get() = when (this) {
        PinnedPosition.Top, PinnedPosition.Middle -> 1.dp
        PinnedPosition.Bottom, PinnedPosition.Single -> 8.dp
        PinnedPosition.None -> 2.5.dp
    }

@Composable
fun pinnedContainerColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (LocalOcsiDarkTheme.current) lerp(scheme.surfaceContainer, scheme.primary, 0.16f)
    else lerp(scheme.surfaceContainerLowest, scheme.primary, 0.09f)
}
