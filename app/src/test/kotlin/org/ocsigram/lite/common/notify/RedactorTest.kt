package org.ocsigram.lite.common.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RedactorTest {
    @Test
    fun preservesDateAndTimeAndRedactsSensitiveValues() {
        val text = "2026-12-27T14:03:11.123 D/Tag: phone +380 50 123 45 67 mail test@example.com hash abcdef0123456789abcdef0123456789 id 123456789012"
        val scrubbed = Redactor.scrub(text).orEmpty()

        assertTrue(scrubbed.contains("2026-12-27T14:03:11.123"))
        assertTrue(scrubbed.contains("D/Tag:"))
        assertTrue(scrubbed.contains("[скрыто]"))
        assertEquals("retry after 17", Redactor.scrub("retry after 17"))
    }

    @Test
    fun doesNotRedactShortNumber() {
        assertEquals("retry after 17", Redactor.scrub("retry after 17"))
    }
}
