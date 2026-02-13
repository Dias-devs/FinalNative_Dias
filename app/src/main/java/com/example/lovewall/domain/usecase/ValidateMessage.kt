package com.example.lovewall.domain.usecase

class ValidateMessage {

    private val toxic = setOf(
        "hate", "kill", "die", "stupid", "idiot", "trash" // keep short/simple
    )

    fun validate(text: String): String? {
        val t = text.trim()

        if (t.isBlank()) return "Message can't be empty."
        if (t.length < 3) return "Message is too short."
        if (t.length > 240) return "Message is too long (max 240)."

        if (t.contains("<") || t.contains(">")) return "Invalid characters."

        val lower = t.lowercase()
        if (toxic.any { lower.contains(it) }) return "Please keep LoveWall respectful."

        return null
    }
}