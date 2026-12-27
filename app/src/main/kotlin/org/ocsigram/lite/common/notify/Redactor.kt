package org.ocsigram.lite.common.notify

object Redactor {
    private val phone = Regex("""\+?\d[\d\s().-]{7,}\d""")
    private val email = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
    private val apiHash = Regex("""(?<![0-9a-fA-F])[0-9a-fA-F]{32}(?![0-9a-fA-F])""")
    private val longNumbers = Regex("""(?<![A-Za-z0-9_])(?!code=|chatId=)\d{9,}(?!\d)""")

    fun scrub(text: String?): String? = text?.let {
        var value = it
        value = phone.replace(value, "[скрыто]")
        value = email.replace(value, "[скрыто]")
        value = apiHash.replace(value, "[скрыто]")
        value = longNumbers.replace(value, "[скрыто]")
        value
    }
}
