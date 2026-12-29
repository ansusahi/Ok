package com.example.data.util

import java.util.Locale

object CodeParser {
    private val TOKEN_SPLIT_REGEX = Regex("[\\s,;|/]+")
    private val CODE_FILTER_REGEX = Regex("^[A-Za-z0-9_-]{4,40}$")
    private val URL_REGEX = Regex("^https://[A-Za-z0-9.-]+(:[0-9]+)?(/.*)?$", RegexOption.IGNORE_CASE)

    fun extractCodes(rawText: String, filterEnabled: Boolean): List<String> {
        if (rawText.isBlank()) return emptyList()
        val rawTokens = rawText
            .split(TOKEN_SPLIT_REGEX)
            .map { it.trim().trim('"', '\'', '(', ')', '[', ']', '{', '}', '.', ':') }
            .filter { it.isNotEmpty() }

        val candidates = if (filterEnabled) {
            rawTokens.filter { token ->
                CODE_FILTER_REGEX.matches(token) && token.any { it.isDigit() || it.isUpperCase() }
            }
        } else {
            rawTokens.filter { it.length >= 2 }
        }

        return candidates.distinctBy { it.uppercase(Locale.ROOT) }
    }

    fun isValidOptionalHttpsUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.isEmpty() || URL_REGEX.matches(trimmed)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return when {
            kb < 1024.0 -> String.format(Locale.US, "%.1f KB", kb)
            else -> String.format(Locale.US, "%.2f MB", kb / 1024.0)
        }
    }
}
