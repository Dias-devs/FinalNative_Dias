package com.example.lovewall.util

object TagSanitizer {
    fun sanitize(raw: String): List<String> =
        raw.split(",")
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { it.lowercase() }
            .map { it.replace(Regex("[^a-z0-9 _-]"), "") }
            .map { it.replace(Regex("\\s+"), " ").trim() }
            .filter { it.isNotBlank() }
            .map { it.take(24) }
            .distinct()
            .take(5)
            .toList()
}