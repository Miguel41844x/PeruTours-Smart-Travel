package com.example.perutours.data.remote.gemini

import com.example.perutours.BuildConfig
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * API REST de Gemini para la HU10 (servicio de recomendación inteligente).
 *
 * En desarrollo, la clave de local.properties se envía en el encabezado de
 * Gemini. La compilación de Play usa Firebase AI Logic.
 */
interface GeminiApiService {

    @POST("models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String = BuildConfig.GEMINI_API_KEY,
        @Body request: GeminiGenerateRequest
    ): GeminiGenerateResponse
}
