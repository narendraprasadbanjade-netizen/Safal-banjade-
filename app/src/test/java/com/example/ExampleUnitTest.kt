package com.example

import com.example.data.ai.GeminiSocialAssistant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun aiAssistant_generatesEnhancementsSuccessfully() = runBlocking {
        val result = GeminiSocialAssistant.generatePostEnhancement("Exploring modern architectural design", "CAPTION")
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun aiAssistant_generatesHashtagsSuccessfully() = runBlocking {
        val result = GeminiSocialAssistant.generatePostEnhancement("Mobile software innovation", "HASHTAGS")
        assertNotNull(result)
        assertTrue(result.contains("#"))
    }
}
