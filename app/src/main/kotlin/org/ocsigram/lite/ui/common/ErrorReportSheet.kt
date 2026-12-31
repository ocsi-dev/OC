@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.ocsigram.lite.ui.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.ocsigram.lite.R
import org.ocsigram.lite.common.AppError
import org.ocsigram.lite.common.notify.ErrorReport

private val errorReportTimeFormatter = DateTimeFormatter
    .ofPattern("dd.MM.yyyy HH:mm:ss")
    .withZone(ZoneId.systemDefault())
import org.ocsigram.lite.common.notify.toText
import org.ocsigram.lite.common.notify.NotificationCenter

@Composable
fun ErrorReportSheet(
    report: ErrorReport,
    notifications: NotificationCenter,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val copied = remember { mutableStateOf(false) }
    val reportTime = errorReportTimeFormatter.format(report.time)
    val appError = AppError.Unknown(
        code = report.code,
        message = report.technicalMessage,
    )
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.error_report_title))
            Text(
                "$reportTime | ${report.where} | ${report.errorType}" +
                    (report.code?.let { " | код $it" } ?: ""),
            )
            Text(stringResource(R.string.error_report_what))
            Text(appError.userMessage(context))
            Text(stringResource(R.string.error_report_technical))
            Card(modifier = Modifier.fillMaxWidth()) {
                SelectionContainer {
                    Text(
                        text = report.toText(),
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = {
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("OcsiGram report", report.toText()),
                    )
                    copied.value = true
                }) {
                    Text(stringResource(R.string.action_copy))
                }
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.error_report_share_subject))
                        putExtra(Intent.EXTRA_TEXT, report.toText().take(100_000))
                    }
                    context.startActivity(
                        Intent.createChooser(intent, context.getString(R.string.action_share)),
                    )
                }) {
                    Text(stringResource(R.string.action_share))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
            if (copied.value) {
                Text(stringResource(R.string.notice_report_copied))
            }
        }
    }
}
