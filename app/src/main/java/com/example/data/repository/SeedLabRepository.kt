package com.example.data.repository

import com.example.data.local.ActiveTaskEntity
import com.example.data.local.HarvestedAssetEntity
import com.example.data.local.SeedEntity
import com.example.data.local.SeedLabDao
import com.example.data.local.SeedLabPopulator
import com.example.data.local.ValidationReportEntity
import com.example.data.local.WorkspacePrefsEntity
import com.example.domain.model.PurityCheckResult
import com.example.domain.model.RefinementCatalyst
import com.example.domain.repository.AgentValidatorRepository
import kotlinx.coroutines.flow.Flow

class SeedLabRepository(
    private val dao: SeedLabDao,
    private val agentRepository: AgentValidatorRepository
) {
    val prefs: Flow<WorkspacePrefsEntity?> = dao.observePrefs()
    val seeds: Flow<List<SeedEntity>> = dao.observeSeeds()
    val activeTasks: Flow<List<ActiveTaskEntity>> = dao.observeActiveTasks()
    val harvestedAssets: Flow<List<HarvestedAssetEntity>> = dao.observeHarvestedAssets()

    suspend fun initializeSeedData() {
        SeedLabPopulator.seedIfEmpty(dao)
    }

    suspend fun toggleLanguage() {
        val current = dao.getPrefsOnce() ?: WorkspacePrefsEntity()
        dao.upsertPrefs(current.copy(isArabic = !current.isArabic))
    }

    suspend fun createCustomSeed(
        titleEn: String,
        titleAr: String,
        category: String,
        descriptionEn: String,
        systemPrompt: String
    ): Result<SeedEntity> {
        val cleanTitleEn = titleEn.trim()
        if (cleanTitleEn.isBlank()) return Result.failure(IllegalArgumentException("Seed title is required"))
        val entity = SeedEntity(
            titleEn = cleanTitleEn,
            titleAr = titleAr.trim().ifBlank { cleanTitleEn },
            category = category,
            descriptionEn = descriptionEn.trim().ifBlank { "Custom workflow seed" },
            descriptionAr = descriptionEn.trim().ifBlank { "بذرة سير عمل مخصصة" },
            systemPrompt = systemPrompt.trim().ifBlank { "Synthesize structured actionable output." },
            defaultTone = "Focused",
            isCustom = true,
            createdAt = System.currentTimeMillis()
        )
        val id = dao.insertSeed(entity).toInt()
        return Result.success(entity.copy(id = id))
    }

    suspend fun plantSeed(seedId: Int, customTitle: String? = null, prefillContext: String = ""): Result<ActiveTaskEntity> {
        val seed = dao.getSeedById(seedId) ?: return Result.failure(IllegalStateException("Seed not found"))
        val now = System.currentTimeMillis()
        val hasPrefill = prefillContext.isNotBlank()
        val task = ActiveTaskEntity(
            seedId = seed.id,
            taskTitleEn = customTitle?.takeIf { it.isNotBlank() } ?: seed.titleEn,
            taskTitleAr = customTitle?.takeIf { it.isNotBlank() } ?: seed.titleAr,
            stage = if (hasPrefill) "GROWING" else "SEEDED",
            contextInput = prefillContext,
            appliedCatalysts = "",
            reasoningSteps = if (hasPrefill) {
                "• [Seeded] Planted from Vault template.\n• [Context] Pre-loaded template content."
            } else {
                "• [Seeded] Planted ${seed.titleEn}. Ready for Cloud Water context."
            },
            currentOutput = if (hasPrefill) prefillContext else "[Sample Output • Ready]\nAwaiting Cloud Water context for ${seed.titleEn}...",
            hydrationCount = if (hasPrefill) 1 else 0,
            catalystCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val id = dao.insertTask(task).toInt()
        return Result.success(task.copy(id = id))
    }

    suspend fun feedContext(taskId: Int, newContext: String): Result<ActiveTaskEntity> {
        val task = dao.getTaskById(taskId) ?: return Result.failure(IllegalStateException("Task not found"))
        val seed = dao.getSeedById(task.seedId) ?: return Result.failure(IllegalStateException("Seed not found"))
        val isArabic = dao.getPrefsOnce()?.isArabic == true

        val result = agentRepository.nurtureWithContext(
            seed = seed,
            previousOutput = task.currentOutput,
            newContext = newContext,
            isArabic = isArabic
        )

        val mergedContext = if (task.contextInput.isBlank()) newContext.trim() else "${task.contextInput}\n${newContext.trim()}"
        val updated = task.copy(
            stage = "GROWING",
            contextInput = mergedContext,
            reasoningSteps = "${task.reasoningSteps}\n${result.reasoningStep}",
            currentOutput = result.updatedOutput,
            hydrationCount = task.hydrationCount + 1,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateTask(updated)
        return Result.success(updated)
    }

    suspend fun applyCatalyst(taskId: Int, catalyst: RefinementCatalyst): Result<ActiveTaskEntity> {
        val task = dao.getTaskById(taskId) ?: return Result.failure(IllegalStateException("Task not found"))
        val seed = dao.getSeedById(task.seedId) ?: return Result.failure(IllegalStateException("Seed not found"))
        val isArabic = dao.getPrefsOnce()?.isArabic == true

        val result = agentRepository.applyCatalyst(
            seed = seed,
            currentOutput = task.currentOutput,
            catalyst = catalyst,
            isArabic = isArabic
        )

        val updatedCatalysts = (task.appliedCatalysts.split(",").filter { it.isNotBlank() } + catalyst.key)
            .distinct()
            .joinToString(",")

        val updated = task.copy(
            stage = "GROWING",
            appliedCatalysts = updatedCatalysts,
            reasoningSteps = "${task.reasoningSteps}\n${result.reasoningStep}",
            currentOutput = result.updatedOutput,
            catalystCount = task.catalystCount + 1,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateTask(updated)
        return Result.success(updated)
    }

    suspend fun runPurityValidator(taskId: Int): Result<PurityCheckResult> {
        val task = dao.getTaskById(taskId) ?: return Result.failure(IllegalStateException("Task not found"))
        val seed = dao.getSeedById(task.seedId) ?: return Result.failure(IllegalStateException("Seed not found"))
        val isArabic = dao.getPrefsOnce()?.isArabic == true

        dao.updateTask(task.copy(stage = "VALIDATING", updatedAt = System.currentTimeMillis()))

        val check = agentRepository.runPurityGate(
            seed = seed,
            currentOutput = task.currentOutput,
            contextUsed = task.contextInput,
            isArabic = isArabic
        )

        val now = System.currentTimeMillis()
        dao.insertValidationReport(
            ValidationReportEntity(
                taskId = task.id,
                clarityScore = check.clarityScore,
                structureScore = check.structureScore,
                completenessScore = check.completenessScore,
                piiScrubbedScore = check.piiScrubbedScore,
                overallPurity = check.overallPurity,
                detectedPiiCount = check.detectedPiiCount,
                scrubbedOutput = check.scrubbedOutput,
                summaryEn = check.summaryEn,
                summaryAr = check.summaryAr,
                validatedAt = now
            )
        )

        dao.updateTask(
            task.copy(
                stage = "READY_TO_HARVEST",
                currentOutput = check.scrubbedOutput,
                reasoningSteps = "${task.reasoningSteps}\n• [Purity Gate] Score ${check.overallPurity}/100 (PII scrubbed: ${check.detectedPiiCount}).",
                updatedAt = now
            )
        )

        return Result.success(check)
    }

    suspend fun harvestTaskToVault(taskId: Int): Result<HarvestedAssetEntity> {
        val task = dao.getTaskById(taskId) ?: return Result.failure(IllegalStateException("Task not found"))
        val seed = dao.getSeedById(task.seedId)
        val report = dao.getLatestReportForTask(taskId)
        val purity = report?.overallPurity ?: 90
        val cleanBody = report?.scrubbedOutput ?: task.currentOutput

        val escapedJsonBody = cleanBody
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")

        val jsonPayload = """
            {
              "title": "${task.taskTitleEn.replace("\"", "'")}",
              "category": "${seed?.category ?: "RESEARCH"}",
              "purityScore": $purity,
              "content": "$escapedJsonBody"
            }
        """.trimIndent()

        val plainText = cleanBody
            .replace(Regex("^#+\\s*", RegexOption.MULTILINE), "")
            .replace("**", "")

        val asset = HarvestedAssetEntity(
            sourceSeedId = task.seedId,
            titleEn = task.taskTitleEn,
            titleAr = task.taskTitleAr,
            category = seed?.category ?: "RESEARCH",
            markdownContent = cleanBody,
            jsonContent = jsonPayload,
            plainTextContent = plainText,
            purityScore = purity,
            tags = "${(seed?.category ?: "ai").lowercase()},verified,${if (task.catalystCount > 0) "refined" else "draft"}",
            createdAt = System.currentTimeMillis()
        )

        val newId = dao.insertHarvestedAsset(asset).toInt()
        dao.deleteTaskById(task.id)
        return Result.success(asset.copy(id = newId))
    }

    suspend fun replantAssetAsTemplate(assetId: Int): Result<ActiveTaskEntity> {
        val asset = dao.getAssetById(assetId) ?: return Result.failure(IllegalStateException("Asset not found"))
        return plantSeed(
            seedId = asset.sourceSeedId,
            customTitle = "${asset.titleEn} (v2)",
            prefillContext = asset.plainTextContent
        )
    }

    suspend fun discardTask(taskId: Int) {
        dao.deleteTaskById(taskId)
    }
}
