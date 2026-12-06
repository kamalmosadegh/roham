package io.github.nanomuse.chat

/**
 * Reply-language detection for the Android agent loop, mirroring nanomuse/prompts.py.
 *
 * The phone agent calls the model directly, so the Python runtime's language rule never
 * runs here. The stable prefix only says "reply in the language that best matches the
 * user's input", a generic instruction the model drifts from: with an English-heavy
 * prompt around it, Persian input came back in English. Naming the language explicitly
 * in the per-request runtime context holds it, the way the Python rule names it.
 *
 * Precedence, mirroring the Python rule with the phone's own signals:
 *   1. A fixed SOUL.md `lang` (soul.lang: auto / zh / en / fa, or a language typed in
 *      its own script such as "فارسی") wins.
 *   2. Else the detected language of the user's latest message, when detection names
 *      one outright. Detection wins over the device language here on purpose: the
 *      device is often left in English while the person writes Persian, and the
 *      message they just wrote is the language they are reading.
 *   3. Else the device language.
 *
 * Pure Kotlin, no Android imports, so the unit test runs on the JVM as-is.
 */
object ReplyLanguage {

    /** Letters Persian uses that Arabic does not: pe, che, zhe, gaf, plus the Persian
     * forms of kaf and yeh (Arabic writes ك and ي). Any of them in a message names it
     * Persian; the Arabic range below only fires when none of them is present. */
    private val PERSIAN_LETTERS = setOf('\u067E', '\u0686', '\u0698', '\u06AF', '\u06A9', '\u06CC')

    private val SCRIPTS: List<Pair<String, List<CharRange>>> = listOf(
        "Japanese" to listOf('\u3040'..'\u30FF'),
        "Korean" to listOf('\uAC00'..'\uD7AF', '\u1100'..'\u11FF'),
        "Chinese" to listOf('\u4E00'..'\u9FFF', '\u3400'..'\u4DBF'),
        "Russian" to listOf('\u0400'..'\u04FF'),
        "Arabic" to listOf('\u0600'..'\u06FF'),
        "Hebrew" to listOf('\u0590'..'\u05FF'),
        "Thai" to listOf('\u0E00'..'\u0E7F'),
        "Greek" to listOf('\u0370'..'\u03FF'),
        "Hindi" to listOf('\u0900'..'\u097F'),
    )

    /** Function words that make a Latin-script sentence English rather than Spanish or
     * French; two of them in a message are enough to name the language outright. */
    private val ENGLISH_WORDS = setOf(
        "the", "a", "an", "and", "to", "of", "in", "on", "for", "with",
        "me", "my", "you", "your", "is", "are", "what", "when", "how",
        "tell", "open", "make", "remind", "find", "reply", "please",
    )

    private const val ENGLISH_HEDGE = "English (or whichever language the message is actually written in)"

    /** BCP-47 tags the clients send to the names the rule writes, mirroring the Python table. */
    private val LANGUAGE_NAMES: Map<String, String> = mapOf(
        "en" to "English",
        "zh" to "Chinese (Simplified)",
        "zh-cn" to "Chinese (Simplified)",
        "zh-sg" to "Chinese (Simplified)",
        "zh-hans" to "Chinese (Simplified)",
        "zh-tw" to "Chinese (Traditional)",
        "zh-hk" to "Chinese (Traditional)",
        "zh-mo" to "Chinese (Traditional)",
        "zh-hant" to "Chinese (Traditional)",
        "ja" to "Japanese",
        "ko" to "Korean",
        "de" to "German",
        "fr" to "French",
        "es" to "Spanish",
        "pt" to "Portuguese",
        "it" to "Italian",
        "nl" to "Dutch",
        "pl" to "Polish",
        "ro" to "Romanian",
        "ru" to "Russian",
        "tr" to "Turkish",
        "ar" to "Arabic",
        "he" to "Hebrew",
        "hi" to "Hindi",
        "th" to "Thai",
        "vi" to "Vietnamese",
        "id" to "Indonesian",
        "in" to "Indonesian",
        "ms" to "Malay",
        "fil" to "Filipino",
        "tl" to "Filipino",
        "uk" to "Ukrainian",
        "el" to "Greek",
        "cs" to "Czech",
        "sv" to "Swedish",
        "da" to "Danish",
        "fi" to "Finnish",
        "nb" to "Norwegian",
        "no" to "Norwegian",
        "hu" to "Hungarian",
        "fa" to "Persian",
        "bn" to "Bengali",
    )

    /** A language written in its own script, as a person types it in SOUL.md ("فارسی"). */
    private val LANGUAGE_NATIVE_NAMES: Map<String, String> = mapOf(
        "فارسی" to "Persian",
    )

    /** A detected language name to the BCP-47 tag a hub `task` frame carries. */
    private val DETECTED_TAGS: Map<String, String> = mapOf(
        "Persian" to "fa",
        "Arabic" to "ar",
        "Chinese" to "zh",
        "Japanese" to "ja",
        "Korean" to "ko",
        "Russian" to "ru",
        "Hebrew" to "he",
        "Thai" to "th",
        "Greek" to "el",
        "Hindi" to "hi",
        "English" to "en",
    )

    /** Where the reply language came from, for the runtime-context line. */
    enum class Source { FIXED, DETECTED, DEVICE }

    data class Resolved(val name: String, val source: Source)

    /**
     * Best-effort script detection for the language rule. Returns a language name for
     * scripts that identify the language unambiguously; for Latin script, "English"
     * when the message reads as English (two of its function words), else a hedged
     * "English (or whichever language the message is actually written in)", so Spanish
     * or French users are not told they write English. Persian is told apart from
     * Arabic first: a message with a Persian-only letter (پ چ ژ گ) or the Persian forms
     * of kaf and yeh (ک ی) is Persian, and only Arabic script without any of them is
     * Arabic.
     */
    fun detectLanguage(text: String): String {
        if (text.any { it in PERSIAN_LETTERS }) return "Persian"
        for ((name, ranges) in SCRIPTS) {
            if (text.any { ch -> ranges.any { range -> ch in range } }) return name
        }
        val words = Regex("[a-z']+").findAll(text.lowercase()).map { it.value }.toList()
        if (words.count { it in ENGLISH_WORDS } >= 2) return "English"
        return ENGLISH_HEDGE
    }

    /**
     * The language a BCP-47 tag names, as the language rule writes it: `zh-CN` and
     * `zh-Hans` are "Chinese (Simplified)", `zh-TW` "Chinese (Traditional)", `pt-BR`
     * "Portuguese". Android's `in`/`tl` and `_` separators are taken too, and so is a
     * language typed in its own script ("فارسی" is "Persian"). Empty or unknown returns
     * "" and the caller falls back to the message's script.
     */
    fun languageName(tag: String): String {
        val t = tag.trim().replace('_', '-').lowercase()
        if (t.isEmpty() || t.length > 20 || !t.all { it.isLetterOrDigit() || it == '-' }) return ""
        LANGUAGE_NAMES[t]?.let { return it }
        val parts = t.split("-")
        if (parts[0] == "zh" && parts.size > 1) {
            // zh-Hant-TW, zh-Hans-CN: the script subtag decides, then the region
            for (p in parts.drop(1)) {
                if (p in setOf("hant", "hans", "tw", "hk", "mo", "cn", "sg")) {
                    return LANGUAGE_NAMES["zh-$p"] ?: ""
                }
            }
        }
        LANGUAGE_NAMES[parts[0]]?.let { return it }
        // Arabic yeh and kaf typed in place of the Persian ones still name the language.
        val native = parts[0].replace('\u064A', '\u06CC').replace('\u0643', '\u06A9')
        return LANGUAGE_NATIVE_NAMES[native] ?: ""
    }

    /**
     * The BCP-47 tag a message answers in when the reply language is "auto": "zh" for
     * Chinese, "fa" for Persian, "en" for anything else. The budget message and the
     * operator's failure note only separate Chinese and Persian from English today, so
     * anything else falls back to English.
     */
    fun replyTag(text: String): String =
        when (detectLanguage(text)) {
            "Chinese" -> "zh"
            "Persian" -> "fa"
            else -> "en"
        }

    /**
     * The reply language for this turn: a fixed SOUL.md `lang` wins; else the detected
     * language of the user's latest message when detection names one outright; else the
     * device language.
     */
    fun resolve(fixedSoulLang: String?, latestUserText: String?, deviceTag: String): Resolved {
        val fixed = fixedSoulLang?.trim().orEmpty()
        if (fixed.isNotEmpty() && !fixed.equals("auto", ignoreCase = true)) {
            val name = languageName(fixed)
            return Resolved(name.ifEmpty { fixed }, Source.FIXED)
        }
        val text = latestUserText?.trim().orEmpty()
        if (text.isNotEmpty()) {
            val detected = detectLanguage(text)
            if (detected != ENGLISH_HEDGE) return Resolved(detected, Source.DETECTED)
        }
        val deviceName = languageName(deviceTag)
        return Resolved(deviceName.ifEmpty { deviceTag.ifEmpty { "English" } }, Source.DEVICE)
    }

    /**
     * The runtime-context line that names the reply language outright, with the reason
     * it was picked. A generic "match the user's input" instruction drifts; naming the
     * language holds it.
     */
    fun directive(fixedSoulLang: String?, latestUserText: String?, deviceTag: String): String {
        val resolved = resolve(fixedSoulLang, latestUserText, deviceTag)
        val reason = when (resolved.source) {
            Source.FIXED -> "SOUL.md fixes the reply language to ${resolved.name}"
            Source.DETECTED -> "the user's latest message is written in ${resolved.name}"
            Source.DEVICE -> "the device language is ${resolved.name} and the latest " +
                "message names no other language"
        }
        return "Reply language: ${resolved.name}. $reason, so every sentence addressed " +
            "to the user is in ${resolved.name}."
    }

    /**
     * The `language` tag a hub `task` frame carries for [text]: the detected language
     * when detection names one outright, else the sending device's screen language.
     * The target answers in it instead of guessing from the text.
     */
    fun outgoingTag(text: String, deviceTag: String): String =
        DETECTED_TAGS[detectLanguage(text)] ?: deviceTag
}
