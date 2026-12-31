package org.ocsigram.lite.ui.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class ChatListColors(
    val title: Color,
    val preview: Color,
    val time: Color,
    val divider: Color,
    val unread: Color,
    val mutedUnread: Color,
    val draft: Color,
    val typing: Color,
    val verified: Color,
    val mutedIcon: Color,
    val pinnedIcon: Color,
    val online: Color,
    val deliverySent: Color,
    val deliveryRead: Color,
    val deliveryFailed: Color,
    val titleStyle: TextStyle,
    val previewStyle: TextStyle,
    val timeStyle: TextStyle,
    val swipePin: Color,
    val swipeArchive: Color,
    val swipeMute: Color,
    val swipeDelete: Color,
)

@Composable
fun chatListColors(): ChatListColors {
    val scheme = MaterialTheme.colorScheme
    return ChatListColors(
        title = scheme.onSurface,
        preview = scheme.onSurfaceVariant,
        time = scheme.onSurfaceVariant,
        divider = Color.Transparent,
        unread = scheme.primary,
        mutedUnread = scheme.outline,
        draft = scheme.error,
        typing = scheme.primary,
        verified = Color(0xFF33A8E6),
        mutedIcon = scheme.onSurfaceVariant,
        pinnedIcon = scheme.onSurfaceVariant,
        online = scheme.primary,
        deliverySent = scheme.onSurfaceVariant,
        deliveryRead = scheme.primary,
        deliveryFailed = scheme.error,
        titleStyle = MaterialTheme.typography.titleMedium.copy(
            color = scheme.onSurface,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        previewStyle = MaterialTheme.typography.bodyMedium.copy(
            color = scheme.onSurfaceVariant,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
        ),
        timeStyle = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant),
        swipePin = scheme.primary,
        swipeArchive = scheme.secondaryContainer,
        swipeMute = scheme.tertiaryContainer,
        swipeDelete = scheme.error,
    )
}
