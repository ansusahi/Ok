package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspace_profiles")
data class WorkspaceProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val tag: String = "Session",
    val trackedAmount: String = "15.00",
    val homeUrl: String = "",
    val giftUrl: String = "",
    val activityUrl: String = "",
    val accountUrl: String = "",
    val isActiveInDeck: Boolean = true,
    val accentIndex: Int = 0,
    val sortOrder: Int = 0
)

@Entity(tableName = "queued_codes")
data class QueuedCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val source: String = "Clipboard",
    val isUsed: Boolean = false,
    val isSelected: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "monitor_configs")
data class MonitorConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val channelHandle: String,
    val keywordPrefix: String = "",
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
