package org.ocsigram.lite.common.notify

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.ocsigram.lite.common.AppLogger
import java.io.File
import java.time.Instant
import java.util.UUID

class ErrorReportStore(context: Context) {
    private val appContext = context.applicationContext
    private val mutableReports = MutableStateFlow<List<ErrorReport>>(emptyList())
    val reports: StateFlow<List<ErrorReport>> = mutableReports.asStateFlow()

    init {
        load()
    }

    fun add(report: ErrorReport) {
        val redacted = redact(report)
        mutableReports.value = (listOf(redacted) + mutableReports.value).take(30)
        write()
    }

    private fun redact(report: ErrorReport): ErrorReport = report.copy(
        id = UUID.randomUUID().toString(),
        technicalMessage = Redactor.scrub(report.technicalMessage),
        stackTrace = Redactor.scrub(report.stackTrace),
        logTail = report.logTail.mapNotNull(Redactor::scrub),
        where = Redactor.scrub(report.where) ?: report.where,
    )

    private fun file(): File = File(appContext.filesDir, "reports").apply { mkdirs() }
        .resolve("reports.log")

    private fun write() {
        runCatching {
            var text = mutableReports.value.joinToString("\n---report---\n") { it.toText() }
            val max = 200 * 1024
            if (text.toByteArray().size > max) {
                text = text.takeLast(max)
            }
            file().writeText(text)
        }.onFailure {
            AppLogger.e("ErrorReportStore", "Failed to write reports")
        }
    }

    private fun load() {
        runCatching {
            val text = file().takeIf { it.exists() }?.readText().orEmpty()
            if (text.isNotBlank()) {
                mutableReports.value = emptyList()
            }
        }
    }
}
