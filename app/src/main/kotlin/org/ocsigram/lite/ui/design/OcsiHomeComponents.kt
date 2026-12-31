package org.ocsigram.lite.ui.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.io.File
import kotlin.math.roundToInt
import org.ocsigram.lite.R
import org.ocsigram.lite.tdlib.ConnectionState

@Composable
fun OcsiTopBar(
    connectionState: ConnectionState,
    isDark: Boolean,
    titleOverride: String? = null,
    onBack: (() -> Unit)? = null,
    onSavedMessages: () -> Unit,
    onArchive: () -> Unit,
    onThemeToggle: () -> Unit,
    onProxy: () -> Unit,
    onErrorLog: () -> Unit = {},
    showArchiveItem: Boolean = true,
    onLogOut: () -> Unit = {},
    accountPhotoPath: String? = null,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val status = when (connectionState) {
        ConnectionState.WaitingForNetwork -> stringResource(R.string.connection_waiting_network)
        ConnectionState.Connecting -> stringResource(R.string.connection_connecting)
        ConnectionState.ConnectingToProxy -> stringResource(R.string.connection_connecting_proxy)
        ConnectionState.Updating -> stringResource(R.string.connection_updating)
        ConnectionState.Ready -> null
    }
    val appName = stringResource(R.string.chat_app_name)
    val title = titleOverride ?: status ?: appName
    val showPlane = titleOverride == null && status == null
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val color = MaterialTheme.colorScheme.primaryContainer
    val content = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back))
            }
        }
        Box(Modifier.weight(1f)) {
            Surface(shape = CircleShape, color = color, contentColor = content, border = border) {
                Row(
                    modifier = Modifier
                        .height(46.dp)
                        .animateContentSize()
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showPlane) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (accountPhotoPath != null) {
                        Spacer(Modifier.width(18.dp))
                        AsyncImage(
                            model = File(accountPhotoPath),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(34.dp).clip(CircleShape),
                        )
                    } else {
                        Spacer(Modifier.width(10.dp))
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            onClick = onThemeToggle,
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(topStart = 23.dp, bottomStart = 23.dp, topEnd = 10.dp, bottomEnd = 10.dp),
            color = color,
            contentColor = content,
            border = border,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = stringResource(
                        if (isDark) R.string.theme_enable_light else R.string.theme_enable_dark,
                    ),
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Box {
            Surface(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 23.dp, bottomEnd = 23.dp),
                color = color,
                contentColor = content,
                border = border,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.chat_menu_more))
                }
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                shape = RoundedCornerShape(16.dp),
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chat_menu_saved)) },
                    leadingIcon = { Icon(Icons.Rounded.AccountCircle, contentDescription = null) },
                    onClick = { menuExpanded = false; onSavedMessages() },
                )
                if (showArchiveItem) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_menu_archive)) },
                        leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                        onClick = { menuExpanded = false; onArchive() },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chat_menu_proxy)) },
                    leadingIcon = { Icon(Icons.Rounded.Dns, contentDescription = null) },
                    onClick = { menuExpanded = false; onProxy() },
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.error_log_title)) },
                    leadingIcon = { Icon(Icons.Rounded.BugReport, contentDescription = null) },
                    onClick = { menuExpanded = false; onErrorLog() },
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.logout_action)) },
                    onClick = { menuExpanded = false; onLogOut() },
                )
            }
        }
    }
}

data class FloatingTabItem(
    val label: String,
    val icon: ImageVector,
    val badge: Int = 0,
)

@Composable
fun OcsiFloatingTabBar(
    items: List<FloatingTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tabPosition",
    )
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    Surface(
        modifier = modifier
            .widthIn(max = 328.dp)
            .fillMaxWidth()
            .height(56.dp)
            .shadow(8.dp, CircleShape)
            .border(1.dp, borderColor, CircleShape),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        shadowElevation = 8.dp,
    ) {
        BoxWithConstraints(Modifier.padding(4.dp)) {
            val tabWidth = maxWidth / items.size
            Box(
                Modifier
                    .offset { IntOffset((tabWidth.toPx() * position).roundToInt(), 0) }
                    .width(tabWidth)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            )
            Row(Modifier.height(48.dp)) {
                items.forEachIndexed { index, item ->
                    FloatingTab(
                        item = item,
                        selected = index == selectedIndex,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(index) },
                    )
                }
            }
        }
    }
}

@Composable
fun OcsiBottomRow(
    items: List<FloatingTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    showEdit: Boolean,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.height(64.dp).width(240.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(CircleShape)
                            .clickable(onClick = { onSelect(index) }),
                        contentAlignment = Alignment.Center,
                    ) {
                        BadgedBox(
                            badge = {
                                if (item.badge > 0) {
                                    Badge(
                                        containerColor = if (selectedIndex == index)
                                            MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.tertiary,
                                    ) {
                                        Text(item.badge.coerceAtMost(99).toString())
                                    }
                                }
                            },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selectedIndex == index)
                                            MaterialTheme.colorScheme.secondaryContainer
                                        else androidx.compose.ui.graphics.Color.Transparent,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(24.dp),
                                    tint = if (selectedIndex == index)
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (showEdit) {
            Surface(
                onClick = onEdit,
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.chat_new_message),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingTab(
    item: FloatingTabItem,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .semantics { role = Role.Tab }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                item.icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (item.badge > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 7.dp, y = (-4).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.tertiary,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.badge.coerceAtMost(99).toString(),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 9.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = item.label,
            fontSize = 11.sp,
            maxLines = 1,
            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
