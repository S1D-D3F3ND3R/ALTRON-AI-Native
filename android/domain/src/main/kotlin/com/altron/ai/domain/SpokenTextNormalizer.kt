package com.altron.ai.domain

import com.altron.ai.core.LanguageMode

object SpokenTextNormalizer {

    private val codeBlockRegex = Regex("""```[\s\S]*?```""")
    private val markdownCharsRegex = Regex("""[*_`~#>]""")
    private val rupeeRegex = Regex("""₹\s*([0-9,]+(?:\.[0-9]+)?)""")

    fun normalizeForSpeech(text: String, language: LanguageMode): String {
        var cleaned = codeBlockRegex.replace(text, " Code displayed on screen. ")
        cleaned = rupeeRegex.replace(cleaned) { match ->
            val amount = match.groupValues[1].replace(",", "")
            when (language) {
                LanguageMode.MARATHI -> "$amount rupaye"
                LanguageMode.HINDI -> "$amount rupaye"
                else -> "$amount rupees"
            }
        }
        cleaned = markdownCharsRegex.replace(cleaned, "")
        cleaned = cleaned.replace(Regex("""\s+"""), " ").trim()
        return cleaned
    }
}
