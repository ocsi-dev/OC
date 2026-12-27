package org.ocsigram.lite.common.notify

import java.util.concurrent.ConcurrentHashMap
import org.ocsigram.lite.common.AppError

internal object NotificationTiming {
    fun shouldCreateUserReport(error: AppError): Boolean =
        error !is AppError.FloodWait && error !is AppError.Offline

    fun shouldPost(
        lastShown: ConcurrentHashMap<String, Long>,
        key: String,
        now: Long,
    ): Boolean = synchronized(lastShown) {
        lastShown.entries.removeAll { it.value < now - 60_000 }
        val previous = lastShown[key]
        if (previous != null && now - previous < 4_000) return@synchronized false
        lastShown[key] = now
        true
    }

    fun backgroundCount(
        backgroundTimes: ConcurrentHashMap<String, MutableList<Long>>,
        where: String,
        now: Long,
    ): Int = synchronized(backgroundTimes) {
        val values = backgroundTimes.getOrPut(where) { mutableListOf() }
        values.removeAll { it < now - 60_000 }
        values.add(now)
        values.size
    }
}
