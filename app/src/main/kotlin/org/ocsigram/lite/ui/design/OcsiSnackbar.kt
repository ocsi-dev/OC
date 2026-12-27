@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.ocsigram.lite.ui.design

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.ocsigram.lite.R
import org.ocsigram.lite.common.notify.NoticeKind

class OcsiSnackbarVisuals(
    override val message: String,
    val kind: NoticeKind,
    val hasReport: Boolean,
    override val actionLabel: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Long,
    override val withDismissAction: Boolean = true,
) : SnackbarVisuals

@Composable
fun OcsiSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState, modifier) { data ->
        val visuals = data.visuals as? OcsiSnackbarVisuals
        OcsiSnackbar(data, visuals?.kind ?: NoticeKind.Info, visuals?.hasReport == true)
    }
}

data class NoticeColors(
    val container: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color,
    val action: androidx.compose.ui.graphics.Color,
)

@Composable
fun noticeColors(kind: NoticeKind): NoticeColors {
    val scheme = MaterialTheme.colorScheme
    return when (kind) {
        NoticeKind.Info -> NoticeColors(
            scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.primary,
        )
        NoticeKind.Success -> NoticeColors(
            scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary,
        )
        NoticeKind.Warning -> NoticeColors(
            scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary,
        )
        NoticeKind.Error -> NoticeColors(
            scheme.errorContainer, scheme.onErrorContainer, scheme.error,
        )
    }
}

@Composable
private fun OcsiSnackbar(data: SnackbarData, kind: NoticeKind, hasReport: Boolean) {
    val colors = noticeColors(kind)
    val actionSlot: (@Composable () -> Unit)? = when {
        hasReport -> ({
            IconButton(onClick = { data.performAction() }) {
                Icon(OcsiIcons.Report, stringResource(R.string.notice_open_report), tint = colors.action)
            }
        })
        data.visuals.actionLabel != null -> ({
            TextButton(onClick = { data.performAction() }) {
                Text(data.visuals.actionLabel!!, color = colors.action)
            }
        })
        else -> null
    }
    Snackbar(
        modifier = Modifier.padding(horizontal = 12.dp).widthIn(max = 352.dp),
        action = actionSlot,
        dismissAction = {
            IconButton(onClick = { data.dismiss() }) {
                Icon(OcsiIcons.Close, stringResource(R.string.notice_dismiss), tint = colors.content)
            }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = colors.container,
        contentColor = colors.content,
    ) {
        Text(data.visuals.message, maxLines = 4, overflow = TextOverflow.Ellipsis)
    }
}
