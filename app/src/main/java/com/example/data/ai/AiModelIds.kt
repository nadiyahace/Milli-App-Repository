package com.example.data.ai

object AiModelIds {
    // Single source of truth for Gemini model IDs. Change values here only.
    const val PRIMARY_MODEL_ID = "gemini-4-hydrogen"
    const val FALLBACK_MODEL_ID = "gemini-3.5-flash-lite"

    const val PRIMARY_TIMEOUT_MS = 25_000L
    const val FALLBACK_TIMEOUT_MS = 35_000L
    const val RETRY_COUNT = 1

    // Single configurable technician recipient (demo). Change here for real routing later.
    const val TECHNICIAN_RECIPIENT_EMAIL = "hep_maintenance@um.edu.my"
}