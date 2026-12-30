package org.ocsigram.lite.common.notify

import androidx.annotation.StringRes
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.ocsigram.lite.analytics.Analytics
import org.ocsigram.lite.analytics.AnalyticsEvents
import org.ocsigram.lite.common.AppError
import org.ocsigram.lite.common.AppLogger
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class NotificationCenter(
    val reports: ErrorReportStore,
    private val environment: () -> ReportEnvironment,
    private val analytics: Analytics,
) {
    private val channel = Channel<AppNotice>(16, BufferOverflow.DROP_OLDEST)
    val notices: Flow<AppNotice> = channel.receiveAsFlow()
    private val lastShown = ConcurrentHashMap<String, Long>()
    private val backgroundTimes = ConcurrentHashMap<String, MutableList<Long>>()
    private val mutableReportToShow = MutableStateFlow<ErrorReport?>(null)
    val reportToShow: StateFlow<ErrorReport?> = mutableReportToShow.asStateFlow()

    fun info(@StringRes id: Int, vararg args: Any, action: NoticeAction? = null) =
        post(NoticeKind.Info, NoticeText.Res(id, args.toList()), action)

    fun success(@StringRes id: Int, vararg args: Any) =
        post(NoticeKind.Success, NoticeText.Res(id, args.toList()), null)

    fun warning(@StringRes id: Int, vararg args: Any, action: NoticeAction? = null) =
        post(NoticeKind.Warning, NoticeText.Res(id, args.toList()), action)

    fun error(error: AppError, where: String, throwable: Throwable? = null) {
        val kind = if (error is AppError.FloodWait || error is AppError.Offline) {
            NoticeKind.Warning
        } else {
            NoticeKind.Error
        }
        val report = if (kind == NoticeKind.Error &&
            NotificationTiming.shouldCreateUserReport(error)
        ) {
            reports.add(makeReport(error, where, ReportKind.UserAction, throwable))
        } else null
        val key = "error:$where:${errorType(error)}"
        val notice = AppNotice(
            kind = kind,
            text = NoticeText.Err(error),
            report = report,
            key = key,
        )
        if (shouldPost(notice)) {
            channel.trySend(notice)
            analytics.logEvent(
                AnalyticsEvents.ERROR_SHOWN,
                mapOf(
                    AnalyticsEvents.ERROR_TYPE to errorType(error),
                    AnalyticsEvents.ERROR_CODE to (errorCode(error) ?: 0),
                ),
            )
        }
    }

    fun background(error: AppError, where: String, throwable: Throwable? = null) {
        AppLogger.e("Notice", "$where: ${errorType(error)}", throwable)
        val now = System.currentTimeMillis()
        val count = NotificationTiming.backgroundCount(backgroundTimes, where, now)
        if (count >= 3) {
            val report = reports.add(makeReport(error, where, ReportKind.Background, throwable))
            val key = "background:$where"
            val notice = AppNotice(
                NoticeKind.Error,
                NoticeText.Err(error),
                report,
                key = key,
            )
            if (shouldPost(notice)) channel.trySend(notice)
        }
    }

    fun showReport(report: ErrorReport) {
        mutableReportToShow.value = report
    }

    fun openUserReport(error: AppError, where: String, throwable: Throwable? = null) {
        val report = reports.add(makeReport(error, where, ReportKind.UserAction, throwable))
        showReport(report)
    }

    fun dismissReport() {
        mutableReportToShow.value = null
    }

    fun showCrash(report: ErrorReport, crashFile: java.io.File) {
        val notice = AppNotice(
            kind = NoticeKind.Error,
            text = NoticeText.Res(org.ocsigram.lite.R.string.crash_notice_title),
            report = report,
            key = "crash:${crashFile.name}",
        )
        if (shouldPost(notice)) channel.trySend(notice)
    }

    private fun post(kind: NoticeKind, text: NoticeText, action: NoticeAction?) {
        val unique = if (action != null) ":${System.nanoTime()}" else ""
        val key = "$kind:${noticeKeyText(text)}$unique"
        val notice = AppNotice(kind, text, action = action, key = key)
        if (shouldPost(notice)) channel.trySend(notice)
    }

    private fun shouldPost(notice: AppNotice): Boolean {
        val key = notice.key.ifBlank {
            "${notice.kind}:${noticeKeyText(notice.text)}"
        }
        val now = System.currentTimeMillis()
        return NotificationTiming.shouldPost(lastShown, key, now)
    }

    private fun noticeKeyText(text: NoticeText): String = when (text) {
        is NoticeText.Res -> text.id.toString()
        is NoticeText.Err -> errorType(text.error)
    }

    private fun makeReport(
        error: AppError,
        where: String,
        kind: ReportKind,
        throwable: Throwable?,
    ): ErrorReport = ErrorReport(
        id = UUID.randomUUID().toString(),
        time = Instant.now(),
        kind = kind,
        where = where,
        errorType = errorType(error),
        code = errorCode(error),
        technicalMessage = when (error) {
            is AppError.Server -> error.message
            is AppError.Unknown -> error.message
            else -> throwable?.message
        },
        stackTrace = throwable?.let { android.util.Log.getStackTraceString(it) },
        logTail = AppLogger.tail(80),
        environment = environment(),
    )

    private fun errorType(error: AppError): String = when (error) {
        is AppError.FloodWait -> "FloodWait"
        is AppError.Server -> "Server"
        is AppError.Unknown -> "Unknown"
        else -> error::class.simpleName ?: "Unknown"
    }

    private fun errorCode(error: AppError): Int? = when (error) {
        is AppError.Server -> error.code
        is AppError.Unknown -> error.code
        else -> null
    }
}
