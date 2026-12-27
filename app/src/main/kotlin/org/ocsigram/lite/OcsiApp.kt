package org.ocsigram.lite

import android.app.Application
import android.os.StrictMode
import org.ocsigram.lite.common.AppLogger
import org.ocsigram.lite.common.CrashReporter
import org.ocsigram.lite.common.notify.ReportEnvironment
import android.os.Build
import java.util.Locale

class OcsiApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this) {
            if (::container.isInitialized) container.environment() else defaultEnvironment()
        }
        container = AppContainer(this)

        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build(),
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build(),
            )
        }
    }

    private fun defaultEnvironment() = ReportEnvironment(
        appVersion = "${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
        buildType = if (BuildConfig.DEBUG) "debug" else "release",
        applicationId = BuildConfig.APPLICATION_ID,
        android = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        device = "${Build.MANUFACTURER} ${Build.MODEL}",
        locale = Locale.getDefault().toLanguageTag(),
        connectionState = "Unknown",
        authState = "Unknown",
    )
}
