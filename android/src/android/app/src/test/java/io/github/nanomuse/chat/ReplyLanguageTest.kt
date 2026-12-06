package io.github.nanomuse.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplyLanguageTest {
    private val persian = "سلام، لطفا یک ایمیل به مدیر بنویس"
    private val persianShort = "سلام، لطفا یک ایمیل بنویس"
    private val persianLoanwords = "سلام، لطفا قرارداد را بررسی کن و نتیجه را بگو"
    private val arabic = "السلام عليكم، كيف حالك اليوم؟"
    private val chinese = "请帮我写一封邮件"
    private val english = "Please write an email to the manager"

    @Test
    fun `persian is told apart from arabic`() {
        assertEquals("Persian", ReplyLanguage.detectLanguage(persian))
        assertEquals("fa", ReplyLanguage.replyTag(persian))
        // a Persian-only letter alone is enough, with no ک or ی in the message
        assertEquals("Persian", ReplyLanguage.detectLanguage("چرا دیر آمد؟"))
        // Arabic loanwords do not change it while a Persian letter is present
        assertEquals("Persian", ReplyLanguage.detectLanguage(persianLoanwords))
        // Arabic script without a Persian letter stays Arabic (ك and ي are the Arabic forms)
        assertEquals("Arabic", ReplyLanguage.detectLanguage(arabic))
        assertEquals("en", ReplyLanguage.replyTag(arabic))
        assertEquals("Chinese", ReplyLanguage.detectLanguage(chinese))
        assertEquals("zh", ReplyLanguage.replyTag(chinese))
        assertEquals("English", ReplyLanguage.detectLanguage(english))
        assertEquals("en", ReplyLanguage.replyTag(english))
    }

    @Test
    fun `language names come from tags and from persian script`() {
        assertEquals("Persian", ReplyLanguage.languageName("fa"))
        assertEquals("Persian", ReplyLanguage.languageName("fa-IR"))
        assertEquals("Persian", ReplyLanguage.languageName("فارسی"))
        assertEquals("Persian", ReplyLanguage.languageName("فارسي")) // the Arabic yeh spelling
        assertEquals("English", ReplyLanguage.languageName("en"))
        assertEquals("Chinese (Simplified)", ReplyLanguage.languageName("zh-CN"))
        assertEquals("", ReplyLanguage.languageName(""))
        assertEquals("", ReplyLanguage.languageName("tlh"))
    }

    @Test
    fun `a fixed soul language wins over the message and the device`() {
        val resolved = ReplyLanguage.resolve("fa", english, "en-US")
        assertEquals("Persian", resolved.name)
        assertEquals(ReplyLanguage.Source.FIXED, resolved.source)
        val directive = ReplyLanguage.directive("fa", english, "en-US")
        assertTrue("Reply language: Persian" in directive)
        assertTrue("SOUL.md fixes the reply language to Persian" in directive)
    }

    @Test
    fun `a persian message in auto mode names persian for the reply`() {
        val resolved = ReplyLanguage.resolve("auto", persianShort, "en-US")
        assertEquals("Persian", resolved.name)
        assertEquals(ReplyLanguage.Source.DETECTED, resolved.source)
        val directive = ReplyLanguage.directive("auto", persianShort, "en-US")
        assertTrue("Reply language: Persian" in directive)
        assertTrue("latest message is written in Persian" in directive)
    }

    @Test
    fun `no confident detection falls back to the device language`() {
        val resolved = ReplyLanguage.resolve("auto", "Bonjour le monde", "en-US")
        assertEquals("English", resolved.name)
        assertEquals(ReplyLanguage.Source.DEVICE, resolved.source)
    }

    @Test
    fun `outgoing hub tag follows the detected language`() {
        assertEquals("fa", ReplyLanguage.outgoingTag(persian, "en-US"))
        assertEquals("ar", ReplyLanguage.outgoingTag(arabic, "en-US"))
        assertEquals("zh", ReplyLanguage.outgoingTag(chinese, "en-US"))
        assertEquals("en-US", ReplyLanguage.outgoingTag("Bonjour le monde", "en-US"))
    }
}
