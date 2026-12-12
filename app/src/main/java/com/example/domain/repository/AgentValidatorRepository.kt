package com.example.domain.repository

import com.example.data.local.SeedEntity
import com.example.domain.model.AgentExecutionResult
import com.example.domain.model.PurityCheckResult
import com.example.domain.model.RefinementCatalyst

/**
 * Clean AI execution seam.
 * Swap [com.example.data.ai.SampleAgentRepository] with a live Gemini / Firebase AI Logic
 * implementation without modifying ViewModels or UI screens.
 */
interface AgentValidatorRepository {
    suspend fun nurtureWithContext(
        seed: SeedEntity,
        previousOutput: String,
        newContext: String,
        isArabic: Boolean
    ): AgentExecutionResult

    suspend fun applyCatalyst(
        seed: SeedEntity,
        currentOutput: String,
        catalyst: RefinementCatalyst,
        isArabic: Boolean
    ): AgentExecutionResult

    suspend fun runPurityGate(
        seed: SeedEntity,
        currentOutput: String,
        contextUsed: String,
        isArabic: Boolean
    ): PurityCheckResult
}
