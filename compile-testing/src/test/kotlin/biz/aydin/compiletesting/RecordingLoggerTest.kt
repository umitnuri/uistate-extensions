package biz.aydin.compiletesting

import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingLoggerTest {

    @Test
    fun `records all levels without symbols`() {
        val logger = RecordingLogger()
        logger.logging("a logging")
        logger.info("an info")
        logger.warn("a warn")
        logger.error("an error")
        logger.exception(IllegalStateException("kaboom"))
        val messages = logger.messages()
        assertTrue(messages.contains("v: a logging"))
        assertTrue(messages.contains("i: an info"))
        assertTrue(messages.contains("w: a warn"))
        assertTrue(messages.contains("e: an error"))
        assertTrue(messages.contains("kaboom"))
    }
}
