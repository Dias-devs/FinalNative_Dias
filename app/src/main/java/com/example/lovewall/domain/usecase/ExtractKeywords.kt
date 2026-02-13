package com.example.lovewall.domain.usecase

class ExtractKeywords {

    private val toxic = setOf(
        "hate", "kill", "stupid", "idiot", "trash", "die"
    )

    fun extract(text: String): String? {
        val lower = text.lowercase()
        if (toxic.any { lower.contains(it) }) return null

        val words = lower
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }

        val pick = words.take(3).joinToString(" ").trim()
        return pick.ifBlank { "kindness" }
    }
}