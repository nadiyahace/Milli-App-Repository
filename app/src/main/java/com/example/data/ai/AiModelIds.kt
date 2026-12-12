package com.example.data.ai

object AiModelIds {
    // Single source of truth for Gemini model IDs.
    const val PRIMARY_MODEL_ID = "gemini-2.5-flash"
    const val FALLBACK_MODEL_ID = "gemini-1.5-flash"

    const val PRIMARY_TIMEOUT_MS = 25_000L
    const val FALLBACK_TIMEOUT_MS = 35_000L
    const val RETRY_COUNT = 1

    // Configurable technician recipient
    const val TECHNICIAN_RECIPIENT_EMAIL = "hep_maintenance@um.edu.my"
}
