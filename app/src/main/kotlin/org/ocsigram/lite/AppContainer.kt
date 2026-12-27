package org.ocsigram.lite

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.ocsigram.lite.analytics.Analytics
import org.ocsigram.lite.data.auth.AuthRepository
import org.ocsigram.lite.settings.AppSettings
import org.ocsigram.lite.tdlib.TdClient
import org.ocsigram.lite.data.chats.ChatRepository
import org.ocsigram.lite.common.notify.ErrorReportStore
import org.ocsigram.lite.common.notify.NotificationCenter
import org.ocsigram.lite.common.notify.ReportEnvironment
import android.os.Build
import java.util.Locale
import org.ocsigram.lite.common.CrashReporter
import org.ocsigram.lite.common.notify.ErrorReport
import org.ocsigram.lite.common.notify.ReportKind
import java.time.Instant
import java.util.UUID

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val appSettings = AppSettings(applicationContext)
    val analytics = Analytics(applicationContext)
    val tdClient = TdClient(applicationContext)
    val authRepository = AuthRepository(tdClient)
    val reports = ErrorReportStore(applicationContext)
    val notifications = NotificationCenter(reports, ::environment, analytics)
    val chatRepository = ChatRepository(tdClient, applicationContext, notifications)

    init {
        scope.launch {
            appSettings.analyticsEnabled.collect { enabled ->
                analytics.setEnabled(enabled)
            }
        }
        val pendingCrash = CrashReporter.pendingCrash(applicationContext)
        if (pendingCrash != null) {
            val report = runCatching {
                ErrorReport(
                    id = UUID.randomUUID().toString(),
                    time = Instant.ofEpochMilli(
                        pendingCrash.name
                            .substringAfter("crash-", "0")
                            .substringBefore(".")
                            .toLongOrNull() ?: 0L,
                    ),
                    kind = ReportKind.Crash,
                    where = "app.uncaught",
                    errorType = "Crash",
                    code = null,
                    technicalMessage = null,
                    stackTrace = pendingCrash.readText(),
                    logTail = emptyList(),
                    environment = environment(),
                )
            }.getOrNull()
            report?.let {
                reports.add(it)
                notifications.showCrash(it, pendingCrash)
            }
        }
    }

    private fun environment() = ReportEnvironment(
        appVersion = "${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
        buildType = if (BuildConfig.DEBUG) "debug" else "release",
        applicationId = BuildConfig.APPLICATION_ID,
        android = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        device = "${Build.MANUFACTURER} ${Build.MODEL}",
        locale = Locale.getDefault().toLanguageTag(),
        connectionState = tdClient.connectionState.value.name,
        authState = tdClient.authState.value::class.simpleName ?: "Unknown",
    )
}
