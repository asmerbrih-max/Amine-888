package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SeedEntity::class,
        ActiveTaskEntity::class,
        ValidationReportEntity::class,
        HarvestedAssetEntity::class,
        WorkspacePrefsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SeedLabDatabase : RoomDatabase() {
    abstract fun seedLabDao(): SeedLabDao

    companion object {
        @Volatile
        private var INSTANCE: SeedLabDatabase? = null

        fun getInstance(context: Context): SeedLabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SeedLabDatabase::class.java,
                    "seedlab_ai_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedLabPopulator {
    suspend fun seedIfEmpty(dao: SeedLabDao) {
        if (dao.countSeeds() > 0) return

        val now = System.currentTimeMillis()
        dao.upsertPrefs(WorkspacePrefsEntity(id = 1, isArabic = false))

        dao.insertSeeds(
            listOf(
                SeedEntity(
                    id = 1,
                    titleEn = "Research & Summarizer",
                    titleAr = "الباحث والملخّص الذكي",
                    category = "RESEARCH",
                    descriptionEn = "Distills dense articles, PDFs, or raw notes into structured insights and citations.",
                    descriptionAr = "يلخّص المقالات والملاحظات الكثيفة إلى رؤى مهيكلة ونقاط رئيسية.",
                    systemPrompt = "Extract core thesis, 3 evidence pillars, open risks, and next reading steps.",
                    defaultTone = "Analytical"
                ),
                SeedEntity(
                    id = 2,
                    titleEn = "Code Reviewer",
                    titleAr = "مراجع الكود البرمجي",
                    category = "CODING",
                    descriptionEn = "Audits Kotlin/TypeScript snippets for edge cases, security leaks, and clean architecture.",
                    descriptionAr = "يفحص مقتطفات الكود لاكتشاف الثغرات والحالات الحدية وتحسين البنية.",
                    systemPrompt = "Identify concurrency risks, null-safety gaps, and concrete refactoring patches.",
                    defaultTone = "Pragmatic"
                ),
                SeedEntity(
                    id = 3,
                    titleEn = "Study Planner",
                    titleAr = "مخطط المسار الدراسي",
                    category = "STRATEGY",
                    descriptionEn = "Transforms syllabi or topic lists into spaced-repetition milestones and active recall drills.",
                    descriptionAr = "يحوّل المناهج والموضوعات إلى جدول تكرار متباعد وتمارين استرجاع نشط.",
                    systemPrompt = "Break topics into 7-day sprints with checkpoints and practice prompts.",
                    defaultTone = "Coaching"
                ),
                SeedEntity(
                    id = 4,
                    titleEn = "Action-Item Extractor",
                    titleAr = "مستخرج المهام التنفيذية",
                    category = "WRITING",
                    descriptionEn = "Converts messy meeting transcripts into owner-assigned tasks, deadlines, and blockers.",
                    descriptionAr = "يحوّل محاضر الاجتماعات غير المرتبة إلى مهام واضحة بمسؤوليات ومواعيد.",
                    systemPrompt = "Extract owners, deliverables, priorities, and redact personal contact info.",
                    defaultTone = "Crisp"
                ),
                SeedEntity(
                    id = 5,
                    titleEn = "Product Spec Architect",
                    titleAr = "مهندس مواصفات المنتج",
                    category = "STRATEGY",
                    descriptionEn = "Turns rough feature ideas into user stories, acceptance criteria, and edge-case matrices.",
                    descriptionAr = "يحوّل الأفكار الأولية إلى قصص مستخدمين ومعايير قبول ومصفوفة مخاطر.",
                    systemPrompt = "Produce problem statement, scope boundaries, KPIs, and rollout checklist.",
                    defaultTone = "Executive"
                ),
                SeedEntity(
                    id = 6,
                    titleEn = "Bilingual Technical Editor",
                    titleAr = "المحرر التقني ثنائي اللغة",
                    category = "WRITING",
                    descriptionEn = "Polishes technical docs and release notes in crisp English and modern Arabic.",
                    descriptionAr = "يصقل الوثائق التقنية وملاحظات الإصدار بصياغة إنجليزية وعربية احترافية.",
                    systemPrompt = "Preserve technical terminology while optimizing clarity and brevity.",
                    defaultTone = "Editorial"
                )
            )
        )

        dao.insertTask(
            ActiveTaskEntity(
                id = 1,
                seedId = 4,
                taskTitleEn = "Q3 Sync Action Plan",
                taskTitleAr = "خطة مهام اجتماع الربع الثالث",
                stage = "GROWING",
                contextInput = "Met with Nadia (nadia@acme.io) and Omar (+1 415-555-0192). Need API latency under 180ms by Friday and finalize onboarding copy.",
                appliedCatalysts = "ACTION_CHECKLIST",
                reasoningSteps = "• [Seeded] Initialized Action-Item Extractor workflow.\n• [Cloud Water #1] Ingested 126 chars of meeting notes; detected 2 potential PII tokens.\n• [Catalyst] Structured output into owner-mapped action checklist.",
                currentOutput = "[Sample Output • Simulation Mode]\n## Action Items\n- [ ] Reduce API p95 latency below 180ms (Due: Friday)\n- [ ] Finalize onboarding copy & review flow\n\n> Note: Contains contact details pending Purity Validator PII scrubbing.",
                hydrationCount = 1,
                catalystCount = 1,
                createdAt = now - 3600_000L,
                updatedAt = now - 1800_000L
            )
        )

        dao.insertTask(
            ActiveTaskEntity(
                id = 2,
                seedId = 1,
                taskTitleEn = "Edge AI Privacy Brief",
                taskTitleAr = "ملخص خصوصية الذكاء الطرفي",
                stage = "READY_TO_HARVEST",
                contextInput = "On-device Room caching paired with zero-PII prompt validation before cloud inference.",
                appliedCatalysts = "EXECUTIVE_BRIEF,STRUCTURED_JSON",
                reasoningSteps = "• [Seeded] Initialized Research & Summarizer.\n• [Cloud Water #1] Parsed architecture notes.\n• [Catalyst] Applied Executive Brief + Structured Schema.\n• [Purity Gate] Passed at 96/100 (0 PII leaks).",
                currentOutput = "[Sample Output • Simulation Mode]\n### Executive Summary: Edge AI Privacy Architecture\n1. **Local-First State:** Persist user workflows in Room DB before external inference.\n2. **Pre-Flight PII Gate:** Scrub emails, phones, and keys prior to sharing or export.\n3. **Deterministic Audit:** Export verified Markdown/JSON templates for team reuse.",
                hydrationCount = 1,
                catalystCount = 2,
                createdAt = now - 7200_000L,
                updatedAt = now - 600_000L
            )
        )

        dao.insertValidationReport(
            ValidationReportEntity(
                id = 1,
                taskId = 2,
                clarityScore = 96,
                structureScore = 97,
                completenessScore = 94,
                piiScrubbedScore = 99,
                overallPurity = 96,
                detectedPiiCount = 0,
                scrubbedOutput = "[Sample Output • Simulation Mode]\n### Executive Summary: Edge AI Privacy Architecture\n1. **Local-First State:** Persist user workflows in Room DB before external inference.\n2. **Pre-Flight PII Gate:** Scrub emails, phones, and keys prior to sharing or export.\n3. **Deterministic Audit:** Export verified Markdown/JSON templates for team reuse.",
                summaryEn = "Passed all 4 purity gates with 96/100 score and zero PII leaks.",
                summaryAr = "اجتاز جميع بوابات النقاء بدرجة 96/100 دون أي تسريب للبيانات الشخصية.",
                validatedAt = now - 600_000L
            )
        )

        dao.insertHarvestedAssets(
            listOf(
                HarvestedAssetEntity(
                    id = 1,
                    sourceSeedId = 2,
                    titleEn = "Kotlin Coroutine Timeout Pattern",
                    titleAr = "نمط مهلة الكوروتين في كوتلن",
                    category = "CODING",
                    markdownContent = "# Kotlin Coroutine Timeout Pattern\n\n- Always catch `TimeoutCancellationException` before `CancellationException`.\n- Call `currentCoroutineContext().ensureActive()` prior to fallback.\n- Surface typed `UiState.Error` states cleanly.",
                    jsonContent = "{\n  \"title\": \"Kotlin Coroutine Timeout Pattern\",\n  \"category\": \"CODING\",\n  \"purityScore\": 95,\n  \"rules\": [\n    \"Catch TimeoutCancellationException before CancellationException\",\n    \"Ensure active context before fallback\",\n    \"Emit typed UiState.Error\"\n  ]\n}",
                    plainTextContent = "Kotlin Coroutine Timeout Pattern: Catch TimeoutCancellationException before CancellationException, ensureActive before fallback, emit typed UiState.Error.",
                    purityScore = 95,
                    tags = "kotlin,coroutines,reliability",
                    createdAt = now - 86400_000L
                ),
                HarvestedAssetEntity(
                    id = 2,
                    sourceSeedId = 5,
                    titleEn = "MVP Launch Readiness Checklist",
                    titleAr = "قائمة جاهزية إطلاق المنتج الأولي",
                    category = "STRATEGY",
                    markdownContent = "# MVP Launch Readiness Checklist\n\n1. Verify offline-first persistence & seed data.\n2. Confirm PII scrubbing on exportable drafts.\n3. Validate RTL Arabic & LTR English layouts.",
                    jsonContent = "{\n  \"title\": \"MVP Launch Readiness Checklist\",\n  \"category\": \"STRATEGY\",\n  \"purityScore\": 94,\n  \"steps\": [\n    \"Verify offline-first persistence\",\n    \"Confirm PII scrubbing\",\n    \"Validate RTL and LTR layouts\"\n  ]\n}",
                    plainTextContent = "MVP Launch Readiness Checklist: 1) Offline-first persistence, 2) PII scrubbing, 3) RTL/LTR validation.",
                    purityScore = 94,
                    tags = "mvp,launch,strategy",
                    createdAt = now - 43200_000L
                )
            )
        )
    }
}
