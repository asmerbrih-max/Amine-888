package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SeedLabDao {

    @Query("SELECT * FROM workspace_prefs WHERE id = 1")
    fun observePrefs(): Flow<WorkspacePrefsEntity?>

    @Query("SELECT * FROM workspace_prefs WHERE id = 1")
    suspend fun getPrefsOnce(): WorkspacePrefsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrefs(prefs: WorkspacePrefsEntity)

    @Query("SELECT * FROM seeds ORDER BY isCustom DESC, id ASC")
    fun observeSeeds(): Flow<List<SeedEntity>>

    @Query("SELECT COUNT(*) FROM seeds")
    suspend fun countSeeds(): Int

    @Query("SELECT * FROM seeds WHERE id = :seedId")
    suspend fun getSeedById(seedId: Int): SeedEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeeds(seeds: List<SeedEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeed(seed: SeedEntity): Long

    @Query("SELECT * FROM active_tasks ORDER BY updatedAt DESC")
    fun observeActiveTasks(): Flow<List<ActiveTaskEntity>>

    @Query("SELECT * FROM active_tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Int): ActiveTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: ActiveTaskEntity): Long

    @Update
    suspend fun updateTask(task: ActiveTaskEntity)

    @Query("DELETE FROM active_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)

    @Query("SELECT * FROM validation_reports WHERE taskId = :taskId ORDER BY validatedAt DESC LIMIT 1")
    fun observeLatestReportForTask(taskId: Int): Flow<ValidationReportEntity?>

    @Query("SELECT * FROM validation_reports WHERE taskId = :taskId ORDER BY validatedAt DESC LIMIT 1")
    suspend fun getLatestReportForTask(taskId: Int): ValidationReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertValidationReport(report: ValidationReportEntity): Long

    @Query("SELECT * FROM harvested_assets ORDER BY createdAt DESC")
    fun observeHarvestedAssets(): Flow<List<HarvestedAssetEntity>>

    @Query("SELECT * FROM harvested_assets WHERE id = :assetId")
    suspend fun getAssetById(assetId: Int): HarvestedAssetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvestedAssets(assets: List<HarvestedAssetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvestedAsset(asset: HarvestedAssetEntity): Long
}
