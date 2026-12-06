package com.example.perutours.data.remote.gemini

import com.google.gson.annotations.SerializedName

/**
 * Modelos de transporte de la API REST de Gemini
 * (generativelanguage.googleapis.com → generateContent).
 *
 * Solo describen el envelope HTTP; los modelos de dominio de las
 * recomendaciones viven en data/model/Recommendation.kt.
 */

data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiSystemInstruction? = null
)

data class GeminiContent(
    val role: String = "user",
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String,
    val thought: Boolean? = null
)

data class GeminiGenerationConfig(
    val temperature: Double? = null,
    val maxOutputTokens: Int? = null,
    /** "application/json" fuerza a Gemini a responder JSON estricto. */
    @SerializedName("responseMimeType")
    val responseMimeType: String? = null
)

/** Instrucciones de sistema: el REST de Gemini solo espera la lista de partes. */
data class GeminiSystemInstruction(
    val parts: List<GeminiPart>
)

data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate>? = null
) {
    /** Texto completo de la respuesta (primer candidate). */
    fun text(): String = candidates?.firstOrNull()?.text().orEmpty()
}

data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
) {
    /** Une las partes de la respuesta visibles al usuario. */
    fun text(): String =
        content?.parts?.filterNot { it.thought == true }?.mapNotNull { it.text }?.joinToString("").orEmpty()
}
