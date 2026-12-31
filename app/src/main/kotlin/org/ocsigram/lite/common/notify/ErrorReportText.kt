package org.ocsigram.lite.common.notify

import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val errorReportTextTimeFormatter = DateTimeFormatter
    .ofPattern("yyyy-MM-dd HH:mm:ss")
    .withZone(ZoneId.systemDefault())

fun ErrorReport.toText(): String {
    if (rawText != null) return rawText
    val timeText = errorReportTextTimeFormatter.format(time)
    val codeText = code?.toString() ?: "—"
    val stack = stackTrace?.ifBlank { "—" } ?: "—"
    val journal = logTail.joinToString("\n").ifBlank { "—" }
    return buildString {
        append("OcsiGram — отчёт об ошибке\n")
        append("Время: ").append(timeText).append('\n')
        append("Тип: ").append(kind).append(" | Место: ").append(where).append('\n')
        append("Ошибка: ").append(errorType).append(" | код: ").append(codeText).append('\n')
        append("Сообщение: ").append(technicalMessage ?: "—").append('\n')
        append("--- Окружение ---\n")
        append("Версия: ").append(environment.appVersion)
            .append(", ").append(environment.buildType)
            .append(", ").append(environment.applicationId).append('\n')
        append("Android ").append(environment.android).append(", ")
            .append(environment.device).append(", ").append(environment.locale).append('\n')
        append("Соединение: ").append(environment.connectionState)
            .append(" | Вход: ").append(environment.authState).append('\n')
        append("--- Стек ---\n").append(stack).append('\n')
        append("--- Журнал (последние записи) ---\n").append(journal)
    }
}
