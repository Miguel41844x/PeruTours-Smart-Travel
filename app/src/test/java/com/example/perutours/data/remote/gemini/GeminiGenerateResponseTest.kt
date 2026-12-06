package com.example.perutours.data.remote.gemini

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiGenerateResponseTest {
    @Test
    fun readsOnlyTheAnswerPartsFromTheRestResponse() {
        val response = Gson().fromJson(
            """{
                "candidates": [{"content": {"parts": [
                    {"text": "Razonamiento previo", "thought": true},
                    {"text": "Visita "},
                    {"text": "Cusco"}
                ]}}]
            }""".trimIndent(),
            GeminiGenerateResponse::class.java
        )

        assertEquals("Visita Cusco", response.text())
    }
}
