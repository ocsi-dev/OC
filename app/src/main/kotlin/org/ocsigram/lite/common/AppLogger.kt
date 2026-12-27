package org.ocsigram.lite.common

import android.content.Context
import android.util.Log
import java.time.LocalDateTime
import java.util.ArrayDeque

object AppLogger {
    private const val MAX_LINES = 300
    private val lines = ArrayDeque<String>(MAX_LINES)

    fun d(tag: String, message: String) {
        val line = "${LocalDateTime.now()} D/$tag: $message"
        addLine(line)
        if (org.ocsigram.lite.BuildConfig.DEBUG) {
            Log.d(tag, message)
        }
    }

    fun dump(): String = synchronized(lines) {
        lines.joinToString(separator = "\n")
    }

    fun tail(n: Int): List<String> = synchronized(lines) {
        lines.toList().takeLast(n.coerceAtLeast(0))
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        val frames = throwable?.stackTrace?.take(12)?.joinToString("\n") {
            "at ${it.className}.${it.methodName}(${it.fileName}:${it.lineNumber})"
        }.orEmpty()
        val line = "${LocalDateTime.now()} E/$tag: $message" +
            if (throwable == null) "" else
                " ${throwable.javaClass.simpleName}: ${throwable.message.orEmpty()}"
        addLine(line)
        if (frames.isNotEmpty()) frames.lineSequence().forEach(::addLine)
        if (org.ocsigram.lite.BuildConfig.DEBUG) {
            Log.e(tag, message, throwable)
        }
    }

    private fun addLine(line: String) {
        synchronized(lines) {
            if (lines.size >= MAX_LINES) {
                lines.removeFirst()
            }
            lines.addLast(line)
        }
    }
}
