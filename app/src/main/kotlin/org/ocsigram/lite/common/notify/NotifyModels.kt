package org.ocsigram.lite.common.notify

import androidx.annotation.StringRes
import org.ocsigram.lite.common.AppError
import java.time.Instant

enum class NoticeKind { Info, Success, Warning, Error }

sealed interface NoticeText {
    data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : NoticeText
    data class Err(val error: AppError) : NoticeText
}

data class NoticeAction(val label: NoticeText, val onClick: () -> Unit)

data class AppNotice(
    val kind: NoticeKind,
    val text: NoticeText,
    val report: ErrorReport? = null,
    val action: NoticeAction? = null,
    val key: String = "",
)

enum class ReportKind { Crash, UserAction, Background }

data class ReportEnvironment(
    val appVersion: String,
    val buildType: String,
    val applicationId: String,
    val android: String,
    val device: String,
    val locale: String,
    val connectionState: String,
    val authState: String,
)

data class ErrorReport(
    val id: String,
    val time: Instant,
    val kind: ReportKind,
    val where: String,
    val errorType: String,
    val code: Int?,
    val technicalMessage: String?,
    val stackTrace: String?,
    val logTail: List<String>,
    val environment: ReportEnvironment,
    val rawText: String? = null,
)
