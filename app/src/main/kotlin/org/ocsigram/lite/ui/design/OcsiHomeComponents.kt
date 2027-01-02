package org.ocsigram.lite.ui.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.io.File
import kotlin.math.roundToInt
import org.ocsigram.lite.R
import org.ocsigram.lite.settings.ThemeMode
import org.ocsigram.lite.tdlib.ConnectionState

@Composable
fun OcsiTopBar(
    connectionState: ConnectionState,
    isDark: Boolean,
    titleOverride: String? = null,
    onBack: (() -> Unit)? = null,
    onSavedMessages: () -> Unit,
    onArchive: () -> Unit,
    themeMode: ThemeMode,
    onThemeSelect: (ThemeMode) -> Unit,
    onProxy: () -> Unit,
    onErrorLog: () -> Unit = {},
    showArchiveItem: Boolean = true,
    onLogOut: () -> Unit = {},
    accountPhotoPath: String? = null,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (menuExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "menuArrow",
    )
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

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 4.dp),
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
                            .height(44.dp)
                            .animateContentSize()
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showPlane) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ocsi_plane),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (accountPhotoPath != null) {
                            Spacer(Modifier.width(14.dp))
                            AsyncImage(
                                model = File(accountPhotoPath),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(32.dp).clip(CircleShape),
                            )
                        } else {
                            Spacer(Modifier.width(10.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            var themeMenu by remember { mutableStateOf(false) }
            val haptic = LocalHapticFeedback.current
            Box {
                Surface(
                    modifier = Modifier.size(width = 48.dp, height = 44.dp),
                    shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                    color = color,
                    contentColor = content,
                    border = border,
                ) {
                    Box(
                        Modifier.fillMaxSize().combinedClickable(
                            role = Role.Button,
                            onClick = { onThemeSelect(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                themeMenu = true
                            },
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            modifier = Modifier.size(22.dp),
                            contentDescription = stringResource(
                                if (isDark) R.string.theme_enable_light else R.string.theme_enable_dark,
                            ),
                        )
                    }
                }
                OcsiMenu(expanded = themeMenu, onDismiss = { themeMenu = false }) {
                    listOf(
                        ThemeMode.DARK to R.string.theme_dark,
                        ThemeMode.LIGHT to R.string.theme_light,
                        ThemeMode.SYSTEM to R.string.theme_system,
                    ).forEach { (mode, label) ->
                        DropdownMenuItem(
                            text = { Text(stringResource(label)) },
                            trailingIcon = if (mode == themeMode) {
                                { Icon(Icons.Rounded.Check, contentDescription = null) }
                            } else null,
                            onClick = { themeMenu = false; onThemeSelect(mode) },
                        )
                    }
                }
            }
            Spacer(Modifier.width(2.dp))
            Box {
                Surface(
                    onClick = { menuExpanded = !menuExpanded },
                    modifier = Modifier.size(width = 48.dp, height = 44.dp),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 22.dp, bottomEnd = 22.dp),
                    color = color,
                    contentColor = content,
                    border = border,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            stringResource(R.string.chat_menu_more),
                            modifier = Modifier.size(22.dp).rotate(arrowRotation),
                        )
                    }
                }
                OcsiMenu(expanded = menuExpanded, onDismiss = { menuExpanded = false }) {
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
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = { menuExpanded = false; onLogOut() },
                    )
                }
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
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.width(224.dp).height(52.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
            border = border,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    OcsiNavItem(item, index == selectedIndex) { onSelect(index) }
                }
            }
        }
        AnimatedVisibility(
            visible = showEdit,
            enter = expandHorizontally(tween(NAV_ANIM_MS)) + fadeIn(tween(NAV_ANIM_MS)) +
                scaleIn(tween(NAV_ANIM_MS), initialScale = 0.6f),
            exit = shrinkHorizontally(tween(NAV_ANIM_MS)) + fadeOut(tween(NAV_ANIM_MS / 2)) +
                scaleOut(tween(NAV_ANIM_MS), targetScale = 0.6f),
        ) {
            Surface(
                onClick = onEdit,
                modifier = Modifier.padding(start = 8.dp).size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                border = border,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Edit, stringResource(R.string.chat_new_message))
                }
            }
        }
    }
}

private const val NAV_ANIM_MS = 220

@Composable
private fun RowScope.OcsiNavItem(item: FloatingTabItem, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        tween(NAV_ANIM_MS),
        label = "navBackground",
    )
    val tint by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(NAV_ANIM_MS),
        label = "navTint",
    )
    val widthModifier = if (selected) Modifier.weight(1f, fill = false) else Modifier
    Row(
        modifier = widthModifier
            .height(44.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BadgedBox(
            badge = {
                if (item.badge > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) { Text(item.badge.coerceAtMost(99).toString()) }
                }
            },
        ) {
            Icon(
                item.icon,
                contentDescription = if (selected) null else item.label,
                modifier = Modifier.size(22.dp),
                tint = tint,
            )
        }
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(tween(NAV_ANIM_MS)) + fadeIn(tween(NAV_ANIM_MS)),
            exit = shrinkHorizontally(tween(NAV_ANIM_MS)) + fadeOut(tween(NAV_ANIM_MS / 2)),
        ) {
            Text(
                text = item.label,
                modifier = Modifier.padding(start = 8.dp),
                color = tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge,
            )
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
