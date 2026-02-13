package com.example.lovewall

import com.example.lovewall.util.TagSanitizer
import com.example.lovewall.domain.usecase.ValidateMessage
import com.example.lovewall.util.PagingMerge
import org.junit.Assert.*
import org.junit.Test

class MoreUseCaseTests {

    @Test
    fun validateMessage_rejectsTooLong_over240() {
        val uc = ValidateMessage()
        val text = "a".repeat(241)
        val err = uc.validate(text)
        assertNotNull(err)
    }

    @Test
    fun validateMessage_acceptsMaxLength_240() {
        val uc = ValidateMessage()
        val text = "a".repeat(240)
        val err = uc.validate(text)
        assertNull(err)
    }

    @Test
    fun validateMessage_rejectsAngleBrackets_htmlish() {
        val uc = ValidateMessage()
        val err = uc.validate("Hello <b>world</b>")
        assertNotNull(err)
    }

    @Test
    fun tagSanitizer_stripsInvalidCharacters_andLimitsCountAndLength() {
        val raw = "  K!ND@NESS!!!,  hope  , hope , VERYVERYVERYVERYVERYVERYVERYVERYLONGTAG, ok  ,  +++  "
        val tags = TagSanitizer.sanitize(raw)

        assertTrue(tags.size <= 5)

        assertTrue(tags.all { it.matches(Regex("[a-z0-9 _-]+")) })

        assertEquals(tags.toSet().size, tags.size)

        assertTrue(tags.all { it.length <= 24 })

        // sanity: should contain cleaned versions
        assertTrue(tags.contains("kindness"))
        assertTrue(tags.contains("hope"))
    }

    data class FakeBook(val id: String)

    @Test
    fun pagingMerge_appendsAndDeduplicatesById() {
        val old = listOf(FakeBook("1"), FakeBook("2"))
        val new = listOf(FakeBook("2"), FakeBook("3"), FakeBook("3"))

        val merged = PagingMerge.appendDistinct(old, new) { it.id }

        assertEquals(listOf("1", "2", "3"), merged.map { it.id })
    }
}