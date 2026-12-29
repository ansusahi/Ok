package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceProfileDao {
    @Query("SELECT * FROM workspace_profiles ORDER BY sortOrder ASC, id ASC")
    fun observeAllProfiles(): Flow<List<WorkspaceProfileEntity>>

    @Query("SELECT * FROM workspace_profiles WHERE isActiveInDeck = 1 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveProfiles(): Flow<List<WorkspaceProfileEntity>>

    @Query("SELECT COUNT(*) FROM workspace_profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: WorkspaceProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<WorkspaceProfileEntity>)

    @Update
    suspend fun update(profile: WorkspaceProfileEntity)

    @Delete
    suspend fun delete(profile: WorkspaceProfileEntity)
}

@Dao
interface QueuedCodeDao {
    @Query("SELECT * FROM queued_codes ORDER BY isUsed ASC, createdAt DESC")
    fun observeAllCodes(): Flow<List<QueuedCodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(code: QueuedCodeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(codes: List<QueuedCodeEntity>)

    @Update
    suspend fun update(code: QueuedCodeEntity)

    @Query("UPDATE queued_codes SET isUsed = :used WHERE id = :id")
    suspend fun setUsed(id: Long, used: Boolean)

    @Query("UPDATE queued_codes SET isSelected = :selected WHERE id = :id")
    suspend fun setSelected(id: Long, selected: Boolean)

    @Query("UPDATE queued_codes SET isSelected = 0")
    suspend fun clearSelections()

    @Query("DELETE FROM queued_codes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM queued_codes")
    suspend fun clearAll()
}

@Dao
interface MonitorConfigDao {
    @Query("SELECT * FROM monitor_configs ORDER BY createdAt DESC")
    fun observeAllMonitors(): Flow<List<MonitorConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(monitor: MonitorConfigEntity): Long

    @Update
    suspend fun update(monitor: MonitorConfigEntity)

    @Delete
    suspend fun delete(monitor: MonitorConfigEntity)
}
