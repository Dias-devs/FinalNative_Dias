package com.example.lovewall.domain.usecase

class ValidateMessage {
    fun validate(text: String): String? {
        val t = text.trim()
        if (t.length < 5) return "Message is too short (min 5 chars)."
        if (t.length > 240) return "Message is too long (max 240 chars)."
        if (!t.any { it.isLetter() }) return "Message must contain at least one letter."
        return null
    }
}