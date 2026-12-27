package org.ocsigram.lite.common

import android.content.Context
import android.util.Log
import org.ocsigram.lite.BuildConfig
import org.ocsigram.lite.common.notify.ErrorReport
import org.ocsigram.lite.common.notify.ReportEnvironment
import org.ocsigram.lite.common.notify.ReportKind
import org.ocsigram.lite.common.notify.Redactor
import org.ocsigram.lite.common.notify.toText
import java.io.File
import java.time.Instant
import java.util.UUID

object CrashReporter {
    fun install(context: Context, environment: () -> ReportEnvironment) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val report = ErrorReport(
                    id = UUID.randomUUID().toString(),
                    time = Instant.now(),
                    kind = ReportKind.Crash,
                    where = "app.uncaught",
                    errorType = throwable.javaClass.name,
                    code = null,
                    technicalMessage = Redactor.scrub(throwable.message),
                    stackTrace = Redactor.scrub(Log.getStackTraceString(throwable)),
                    logTail = AppLogger.tail(80).mapNotNull(Redactor::scrub),
                    environment = environment(),
                )
                writeCrashFile(context, report.toText())
                pruneCrashFiles(context)
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun pendingCrash(context: Context): File? =
        File(context.filesDir, "crash").takeIf { it.exists() }
            ?.listFiles { file -> file.isFile && file.name.endsWith(".txt") }
            ?.maxByOrNull { it.name }

    fun markSeen(context: Context, file: File) {
        runCatching {
            if (file.exists()) {
                val seen = File(file.parentFile, file.name.replace(".txt", ".seen"))
                file.renameTo(seen)
            }
        }
    }

    private fun writeCrashFile(context: Context, text: String) {
        val dir = File(context.filesDir, "crash").apply { mkdirs() }
        dir.resolve("crash-${System.currentTimeMillis()}.txt").writeText(text)
    }

    private fun pruneCrashFiles(context: Context) {
        val dir = File(context.filesDir, "crash")
        val files = dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.name } ?: return
        files.drop(5).forEach { it.delete() }
    }
}
