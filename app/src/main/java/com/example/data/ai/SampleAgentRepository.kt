package com.example.data.ai

import com.example.data.local.SeedEntity
import com.example.domain.model.AgentExecutionResult
import com.example.domain.model.PurityCheckResult
import com.example.domain.model.RefinementCatalyst
import com.example.domain.repository.AgentValidatorRepository
import kotlinx.coroutines.delay

class SampleAgentRepository : AgentValidatorRepository {

    private val emailRegex = Regex("[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val phoneRegex = Regex("(?:\\+?\\d{1,3}[-.\\s]?)?(?:\\(?\\d{2,4}\\)?[-.\\s]?)?\\d{3,4}[-.\\s]?\\d{4}")
    private val ipRegex = Regex("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b")
    private val secretRegex = Regex("\\b(?:sk-|AIza|ghp_)[A-Za-z0-9_-]{8,}\\b")

    override suspend fun nurtureWithContext(
        seed: SeedEntity,
        previousOutput: String,
        newContext: String,
        isArabic: Boolean
    ): AgentExecutionResult {
        delay(420)
        val cleanSnippet = newContext.trim().ifBlank {
            if (isArabic) "ملاحظات سياقية عامة" else "General task context"
        }

        val bullets = cleanSnippet
            .split(Regex("[.\\n;،]+"))
            .map { it.trim() }
            .filter { it.length > 3 }
            .take(4)
            .ifEmpty { listOf(cleanSnippet) }

        val output = if (isArabic) {
            buildString {
                appendLine("[مخرجات تجريبية • وضع المحاكاة]")
                appendLine("## ${seed.titleAr} — مسودة محدثة")
                appendLine("**الهدف:** ${seed.descriptionAr}")
                appendLine()
                appendLine("### النقاط المستخلصة من السياق:")
                bullets.forEach { item ->
                    appendLine("- $item")
                }
                appendLine()
                append("### التوصية التنفيذية:")
                append(
                    when (seed.category) {
                        "CODING" -> "مراجعة المسارات الحرجة والتأكد من سلامة القيم الفارغة وإغلاق الموارد."
                        "RESEARCH" -> "توثيق الفرضيات الرئيسية وتلخيص الفجوات البحثية للمراجعة."
                        "STRATEGY" -> "تحديد الأولويات على المدى القصير وربط كل مخرج بمؤشر قياس واضح."
                        else -> "صياغة النسخة النهائية بأسلوب واضح ومباشر مع تنقية أي بيانات شخصية."
                    }
                )
            }
        } else {
            buildString {
                appendLine("[Sample Output • Simulation Mode]")
                appendLine("## ${seed.titleEn} — Cultivated Draft")
                appendLine("**Workflow Focus:** ${seed.descriptionEn}")
                appendLine()
                appendLine("### Synthesized Context Signals:")
                bullets.forEach { item ->
                    appendLine("- $item")
                }
                appendLine()
                append("### Next Synthesis:")
                append(
                    when (seed.category) {
                        "CODING" -> "Verify error boundaries, null-safety contracts, and deterministic state transitions."
                        "RESEARCH" -> "Cross-check key claims against source notes and highlight open questions."
                        "STRATEGY" -> "Sequence milestones by impact, assign clear owners, and define success metrics."
                        else -> "Tighten narrative clarity and prepare draft for PII Purity Gate before export."
                    }
                )
            }
        }

        val reasoning = if (isArabic) {
            "• [الماء السحابي] تم دمج ${cleanSnippet.length} حرفاً من السياق وتوليد ${bullets.size} محاور تحليلية."
        } else {
            "• [Cloud Water] Ingested ${cleanSnippet.length} chars of context into ${bullets.size} structured takeaways."
        }

        return AgentExecutionResult(
            updatedOutput = output,
            reasoningStep = reasoning,
            isSampleMode = true
        )
    }

    override suspend fun applyCatalyst(
        seed: SeedEntity,
        currentOutput: String,
        catalyst: RefinementCatalyst,
        isArabic: Boolean
    ): AgentExecutionResult {
        delay(380)
        val coreLines = currentOutput
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("[") && !it.startsWith("#") }
            .take(5)

        val transformed = when (catalyst) {
            RefinementCatalyst.EXECUTIVE_BRIEF -> {
                if (isArabic) {
                    buildString {
                        appendLine("[مخرجات تجريبية • ملخص تنفيذي]")
                        appendLine("### الخلاصة القيادية — ${seed.titleAr}")
                        appendLine("**الخلاصة:** ${coreLines.firstOrNull() ?: seed.descriptionAr}")
                        coreLines.drop(1).take(3).forEachIndexed { idx, line ->
                            appendLine("${idx + 1}. $line")
                        }
                    }.trim()
                } else {
                    buildString {
                        appendLine("[Sample Output • Executive Brief]")
                        appendLine("### Executive Brief — ${seed.titleEn}")
                        appendLine("**TL;DR:** ${coreLines.firstOrNull() ?: seed.descriptionEn}")
                        coreLines.drop(1).take(3).forEachIndexed { idx, line ->
                            appendLine("${idx + 1}. $line")
                        }
                    }.trim()
                }
            }

            RefinementCatalyst.DEEP_TECHNICAL -> {
                if (isArabic) {
                    buildString {
                        appendLine("[مخرجات تجريبية • تحليل تقني معمّق]")
                        appendLine("### المواصفات والاعتبارات التقنية")
                        coreLines.forEach { appendLine("- $it") }
                        append("- **ضمان الجودة:** التحقق من الحالات الحدية، قابلية الاختبار، وفصل طبقة البيانات.")
                    }
                } else {
                    buildString {
                        appendLine("[Sample Output • Deep Technical]")
                        appendLine("### Technical Architecture & Edge Cases")
                        coreLines.forEach { appendLine("- $it") }
                        append("- **Verification:** Validate edge-case invariants, deterministic retries, and clean boundaries.")
                    }
                }
            }

            RefinementCatalyst.STRUCTURED_JSON -> {
                val itemsJson = coreLines.joinToString(",\n    ") {
                    "\"${it.replace("\"", "'")}\""
                }
                """
                [Sample Output • Structured Schema]
                {
                  "agent": "${seed.titleEn}",
                  "category": "${seed.category}",
                  "highlights": [
                    $itemsJson
                  ]
                }
                """.trimIndent()
            }

            RefinementCatalyst.ACTION_CHECKLIST -> {
                if (isArabic) {
                    buildString {
                        appendLine("[مخرجات تجريبية • قائمة مهام عملية]")
                        appendLine("### خطوات التنفيذ الفورية")
                        coreLines.forEach { appendLine("- [ ] ${it.removePrefix("- ").removePrefix("- [ ] ")}") }
                        append("- [ ] فحص النقاء وتصدير النتيجة النهائية")
                    }
                } else {
                    buildString {
                        appendLine("[Sample Output • Action Checklist]")
                        appendLine("### Actionable Next Steps")
                        coreLines.forEach { appendLine("- [ ] ${it.removePrefix("- ").removePrefix("- [ ] ")}") }
                        append("- [ ] Run Purity Gate & harvest to Vault")
                    }
                }
            }
        }

        val reasoning = if (isArabic) {
            "• [محفّز: ${catalyst.labelAr}] تمت إعادة هيكلة المخرجات بنجاح."
        } else {
            "• [Catalyst: ${catalyst.labelEn}] Restructured cultivated draft."
        }

        return AgentExecutionResult(
            updatedOutput = transformed,
            reasoningStep = reasoning,
            isSampleMode = true
        )
    }

    override suspend fun runPurityGate(
        seed: SeedEntity,
        currentOutput: String,
        contextUsed: String,
        isArabic: Boolean
    ): PurityCheckResult {
        delay(450)
        val combined = "$currentOutput\n$contextUsed"

        val emailMatches = emailRegex.findAll(combined).count()
        val phoneMatches = phoneRegex.findAll(combined).count()
        val ipMatches = ipRegex.findAll(combined).count()
        val secretMatches = secretRegex.findAll(combined).count()
        val totalPiiFound = emailMatches + phoneMatches + ipMatches + secretMatches

        val scrubbed = currentOutput
            .replace(emailRegex, "[REDACTED_EMAIL]")
            .replace(phoneRegex, "[REDACTED_PHONE]")
            .replace(ipRegex, "[REDACTED_IP]")
            .replace(secretRegex, "[REDACTED_KEY]")

        val clarity = (88 + (currentOutput.lines().size.coerceAtMost(8))).coerceIn(82, 98)
        val structure = if (currentOutput.contains("#") || currentOutput.contains("{") || currentOutput.contains("-")) 95 else 85
        val completeness = (84 + (contextUsed.length / 25).coerceAtMost(13)).coerceIn(80, 97)
        val piiScore = if (totalPiiFound == 0) 99 else 96 // Scrubbed cleanly!
        val overall = ((clarity * 0.28) + (structure * 0.25) + (completeness * 0.22) + (piiScore * 0.25)).toInt()

        val summaryEn = if (totalPiiFound > 0) {
            "Validated $overall/100. Scrubbed $totalPiiFound sensitive item(s) before Vault export."
        } else {
            "Validated $overall/100. Clean structure and zero PII leaks detected."
        }
        val summaryAr = if (totalPiiFound > 0) {
            "درجة النقاء $overall/100. تمت تنقية $totalPiiFound عنصر حساس قبل التصدير."
        } else {
            "درجة النقاء $overall/100. هيكلة واضحة ودون أي تسريب بيانات شخصية."
        }

        return PurityCheckResult(
            clarityScore = clarity,
            structureScore = structure,
            completenessScore = completeness,
            piiScrubbedScore = piiScore,
            overallPurity = overall,
            detectedPiiCount = totalPiiFound,
            scrubbedOutput = scrubbed,
            summaryEn = summaryEn,
            summaryAr = summaryAr,
            isSampleMode = true
        )
    }
}
