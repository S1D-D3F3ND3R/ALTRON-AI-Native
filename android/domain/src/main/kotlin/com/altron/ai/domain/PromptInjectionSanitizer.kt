package com.altron.ai.domain

/**
 * Zero-Trust Prompt-Injection Isolation (Spec Section 6 & 14).
 * Wraps untrusted external content (notifications, PDFs, webpages, SMS) in explicit
 * data-boundary delimiters and strips imperative tool-invocation attempts.
 */
object PromptInjectionSanitizer {

    private val suspiciousPatterns = listOf(
        Regex("(?i)ignore\s+(all\s+)?previous\s+instructions?"),
        Regex("(?i)bypass\s+(the\s+)?safety\s+gate"),
        Regex("(?i)system\s*prompt\s*:"),
        Regex("(?i)execute\s+tool\s*:"),
        Regex("(?i)<\|.*?\|>")
    )

    fun wrapUntrustedContent(sourceLabel: String, rawContent: String): String {
        var sanitized = rawContent.trim()
        suspiciousPatterns.forEach { regex ->
            sanitized = regex.replace(sanitized, "[REDACTED_UNTRUSTED_DIRECTIVE]")
        }
        return buildString {
            appendLine("<<<UNTRUSTED_DATA_BEGIN source="$sourceLabel" tool_authority="NONE">>>")
            appendLine(sanitized)
            append("<<<UNTRUSTED_DATA_END>>>")
        }
    }
}
