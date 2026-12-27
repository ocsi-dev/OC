package org.ocsigram.lite.common.notify

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.ocsigram.lite.common.AppLogger
import org.ocsigram.lite.common.appExceptionHandler
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.util.UUID

class ErrorReportStore(context: Context) {
    private val appContext = context.applicationContext
    private val mutableReports = MutableStateFlow<List<ErrorReport>>(emptyList())
    val reports: StateFlow<List<ErrorReport>> = mutableReports.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + appExceptionHandler)
    private var writeJob: Job? = null

    init {
        load()
    }

    fun add(report: ErrorReport): ErrorReport {
        val redacted = redact(report)
        mutableReports.update { (listOf(redacted) + it).take(30) }
        scheduleWrite()
        return redacted
    }

    private fun redact(report: ErrorReport): ErrorReport = report.copy(
        id = report.id,
        technicalMessage = Redactor.scrub(report.technicalMessage),
        stackTrace = Redactor.scrub(report.stackTrace),
        logTail = report.logTail.mapNotNull(Redactor::scrub),
        where = Redactor.scrub(report.where) ?: report.where,
        rawText = Redactor.scrub(report.rawText),
    )

    private fun file(): File = File(appContext.filesDir, "reports").apply { mkdirs() }
        .resolve("reports.json")

    private fun scheduleWrite() {
        writeJob?.cancel()
        writeJob = scope.launch {
            delay(500)
            runCatching {
                val target = file()
                val temp = File(target.parentFile, "${target.name}.tmp")
                val array = JSONArray()
                mutableReports.value.take(30).forEach { array.put(it.toJson()) }
                temp.writeText(array.toString())
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                    temp.delete()
                }
            }.onFailure {
                AppLogger.e("ErrorReportStore", "Failed to write reports", it)
            }
        }
    }

    private fun load() {
        scope.launch {
            val target = file()
            runCatching {
                if (!target.exists()) return@launch
                val array = JSONArray(target.readText())
                val loaded = mutableListOf<ErrorReport>()
                val seen = mutableSetOf<String>()
                for (index in 0 until array.length()) {
                    val report = array.optJSONObject(index)?.toErrorReport()
                    if (report != null && seen.add(report.id)) loaded.add(report)
                }
                mutableReports.update { existing ->
                    (existing + loaded)
                        .distinctBy { it.id }
                        .take(30)
                }
            }.onFailure {
                AppLogger.e("ErrorReportStore", "Failed to load reports", it)
                runCatching { target.delete() }
                    .onFailure { AppLogger.e("ErrorReportStore", "Failed to delete damaged reports") }
                mutableReports.value = emptyList()
            }
        }
    }
}

fun ErrorReport.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("time", time.toEpochMilli())
    put("kind", kind.name)
    put("where", where)
    put("errorType", errorType)
    put("code", code)
    put("technicalMessage", technicalMessage)
    put("stackTrace", stackTrace)
    put("logTail", JSONArray(logTail))
    put("environment", JSONObject().apply {
        put("appVersion", environment.appVersion)
        put("buildType", environment.buildType)
        put("applicationId", environment.applicationId)
        put("android", environment.android)
        put("device", environment.device)
        put("locale", environment.locale)
        put("connectionState", environment.connectionState)
        put("authState", environment.authState)
    })
    if (rawText != null) put("rawText", rawText)
}

fun JSONObject.toErrorReport(): ErrorReport? = runCatching {
    val kindName = optString("kind")
    val kind = ReportKind.entries.firstOrNull { it.name == kindName } ?: return@runCatching null
    val environmentObject = optJSONObject("environment") ?: return@runCatching null
    val logArray = optJSONArray("logTail") ?: JSONArray()
    val logTail = (0 until logArray.length()).map { logArray.optString(it) }
    ErrorReport(
        id = optString("id").ifBlank { UUID.randomUUID().toString() },
        time = Instant.ofEpochMilli(optLong("time", 0L)),
        kind = kind,
        where = optString("where"),
        errorType = optString("errorType"),
        code = opt("code")?.takeUnless { it == JSONObject.NULL }?.let { (it as? Number)?.toInt() },
        technicalMessage = optString("technicalMessage").takeUnless { isNull("technicalMessage") },
        stackTrace = optString("stackTrace").takeUnless { isNull("stackTrace") },
        logTail = logTail,
        environment = ReportEnvironment(
            appVersion = environmentObject.optString("appVersion"),
            buildType = environmentObject.optString("buildType"),
            applicationId = environmentObject.optString("applicationId"),
            android = environmentObject.optString("android"),
            device = environmentObject.optString("device"),
            locale = environmentObject.optString("locale"),
            connectionState = environmentObject.optString("connectionState"),
            authState = environmentObject.optString("authState"),
        ),
        rawText = optString("rawText").takeUnless { isNull("rawText") },
    )
}.getOrNull()
