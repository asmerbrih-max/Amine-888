package com.example.domain.model

enum class SeedCategory(val key: String, val labelEn: String, val labelAr: String) {
    ALL("ALL", "All", "الكل"),
    RESEARCH("RESEARCH", "Research", "بحث"),
    CODING("CODING", "Coding", "برمجة"),
    WRITING("WRITING", "Writing", "كتابة"),
    STRATEGY("STRATEGY", "Strategy", "تخطيط")
}

enum class TaskStage(val stepIndex: Int) {
    SEEDED(0),
    GROWING(1),
    VALIDATING(2),
    READY_TO_HARVEST(3);

    companion object {
        fun fromKey(key: String): TaskStage =
            entries.firstOrNull { it.name == key } ?: SEEDED
    }
}

enum class RefinementCatalyst(
    val key: String,
    val labelEn: String,
    val labelAr: String
) {
    EXECUTIVE_BRIEF("EXECUTIVE_BRIEF", "Executive Brief", "ملخص تنفيذي"),
    DEEP_TECHNICAL("DEEP_TECHNICAL", "Deep Technical", "تحليل تقني معمّق"),
    STRUCTURED_JSON("STRUCTURED_JSON", "Structured Schema", "هيكلة منظمة"),
    ACTION_CHECKLIST("ACTION_CHECKLIST", "Action Checklist", "قائمة مهام عملية")
}

enum class ExportFormat(val label: String) {
    MARKDOWN("Markdown"),
    JSON("JSON"),
    TEXT("Text")
}

data class AgentExecutionResult(
    val updatedOutput: String,
    val reasoningStep: String,
    val isSampleMode: Boolean = true
)

data class PurityCheckResult(
    val clarityScore: Int,
    val structureScore: Int,
    val completenessScore: Int,
    val piiScrubbedScore: Int,
    val overallPurity: Int,
    val detectedPiiCount: Int,
    val scrubbedOutput: String,
    val summaryEn: String,
    val summaryAr: String,
    val isSampleMode: Boolean = true
)
