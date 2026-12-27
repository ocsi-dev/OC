package org.ocsigram.lite.common.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ocsigram.lite.common.AppError
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class NotificationAndReportTest {
    @Test
    fun floodWaitDoesNotCreateReport() {
        assertFalse(NotificationTiming.shouldCreateUserReport(AppError.FloodWait(30)))
        assertFalse(NotificationTiming.shouldCreateUserReport(AppError.Offline))
    }
    @Test
    fun identicalNoticeWithinFourSecondsIsSuppressed() {
        val shown = ConcurrentHashMap<String, Long>()
        assertTrue(NotificationTiming.shouldPost(shown, "same", 1_000L))
        assertFalse(NotificationTiming.shouldPost(shown, "same", 4_999L))
        assertTrue(NotificationTiming.shouldPost(shown, "same", 5_001L))
    }

    @Test
    fun thirdBackgroundFailureWithinMinuteIsReported() {
        val times = ConcurrentHashMap<String, MutableList<Long>>()
        assertEquals(1, NotificationTiming.backgroundCount(times, "chat.load", 1_000L))
        assertEquals(2, NotificationTiming.backgroundCount(times, "chat.load", 10_000L))
        assertEquals(3, NotificationTiming.backgroundCount(times, "chat.load", 20_000L))
    }

    @Test
    fun reportJsonRoundTripPreservesFields() {
        val report = ErrorReport(
            id = "report-1",
            time = Instant.ofEpochMilli(1_765_000_000_000L),
            kind = ReportKind.UserAction,
            where = "chats.pin",
            errorType = "Server",
            code = 503,
            technicalMessage = "Service unavailable",
            stackTrace = "trace",
            logTail = listOf("line 1", "line 2"),
            environment = ReportEnvironment(
                appVersion = "1",
                buildType = "debug",
                applicationId = "org.ocsigram.lite",
                android = "16",
                device = "Test",
                locale = "ru-RU",
                connectionState = "Ready",
                authState = "Ready",
            ),
            rawText = "raw crash",
        )

        val decoded = report.toJson().toErrorReport()
        assertEquals(report, decoded)
    }

    @Test
    fun toTextUsesRawTextWhenPresent() {
        val report = ErrorReport(
            id = "crash",
            time = Instant.now(),
            kind = ReportKind.Crash,
            where = "app.uncaught",
            errorType = "Crash",
            code = null,
            technicalMessage = null,
            stackTrace = null,
            logTail = emptyList(),
            environment = ReportEnvironment("", "", "", "", "", "", "", ""),
            rawText = "raw crash text",
        )

        assertEquals("raw crash text", report.toText())
    }
}
