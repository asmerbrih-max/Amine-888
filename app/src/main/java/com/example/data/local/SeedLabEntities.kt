package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seeds")
data class SeedEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleAr: String,
    val category: String, // RESEARCH | CODING | WRITING | STRATEGY
    val descriptionEn: String,
    val descriptionAr: String,
    val systemPrompt: String,
    val defaultTone: String,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_tasks")
data class ActiveTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val seedId: Int,
    val taskTitleEn: String,
    val taskTitleAr: String,
    val stage: String, // SEEDED | GROWING | VALIDATING | READY_TO_HARVEST
    val contextInput: String,
    val appliedCatalysts: String, // comma-separated catalyst keys
    val reasoningSteps: String,
    val currentOutput: String,
    val hydrationCount: Int,
    val catalystCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "validation_reports")
data class ValidationReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int,
    val clarityScore: Int,
    val structureScore: Int,
    val completenessScore: Int,
    val piiScrubbedScore: Int,
    val overallPurity: Int,
    val detectedPiiCount: Int,
    val scrubbedOutput: String,
    val summaryEn: String,
    val summaryAr: String,
    val validatedAt: Long
)

@Entity(tableName = "harvested_assets")
data class HarvestedAssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceSeedId: Int,
    val titleEn: String,
    val titleAr: String,
    val category: String,
    val markdownContent: String,
    val jsonContent: String,
    val plainTextContent: String,
    val purityScore: Int,
    val tags: String,
    val createdAt: Long
)

@Entity(tableName = "workspace_prefs")
data class WorkspacePrefsEntity(
    @PrimaryKey val id: Int = 1,
    val isArabic: Boolean = false
)
