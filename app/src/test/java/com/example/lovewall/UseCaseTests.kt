package com.example.lovewall

import com.example.lovewall.domain.usecase.ComputePositivity
import com.example.lovewall.domain.usecase.ExtractKeywords
import com.example.lovewall.domain.usecase.ValidateMessage
import org.junit.Assert.*
import org.junit.Test

class UseCaseTests {

    @Test
    fun validateMessage_rejectsTooShort() {
        val uc = ValidateMessage()
        val err = uc.validate("hi")
        assertNotNull(err)
    }

    @Test
    fun validateMessage_rejectsNoLetters() {
        val uc = ValidateMessage()
        val err = uc.validate("!!!!! 12345")
        assertNotNull(err)
    }

    @Test
    fun validateMessage_acceptsValidText() {
        val uc = ValidateMessage()
        val err = uc.validate("You matter. Keep going 💛")
        assertNull(err)
    }

    @Test
    fun extractKeywords_returnsFallbackWhenEmpty() {
        val uc = ExtractKeywords()
        val q = uc.extract("### !!! 123")
        assertEquals("kindness", q)
    }

    @Test
    fun positivityScore_prefersNewerWhenLikesEqual() {
        val uc = ComputePositivity()
        val now = 1_000_000L

        val newer = now - 1_000L * 60L * 60L * 1L   // 1 hour ago
        val older = now - 1_000L * 60L * 60L * 24L  // 24 hours ago

        val scoreNew = uc.score(likeCount = 2, createdAt = newer, now = now)
        val scoreOld = uc.score(likeCount = 2, createdAt = older, now = now)

        assertTrue(scoreNew > scoreOld)
    }
}