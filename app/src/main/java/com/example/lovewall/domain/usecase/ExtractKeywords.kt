package com.example.lovewall.domain.usecase

class ExtractKeywords {
    fun extract(text: String): String {
        return text.lowercase()
            .replace(Regex("[^a-z\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 }
            .distinct()
            .take(3)
            .joinToString(" ")
            .ifBlank { "kindness" }
    }
}