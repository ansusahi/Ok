package com.example.data.repository

import android.content.Context
import android.webkit.WebStorage
import com.example.data.local.MonitorConfigDao
import com.example.data.local.MonitorConfigEntity
import com.example.data.local.QueuedCodeDao
import com.example.data.local.QueuedCodeEntity
import com.example.data.local.WorkspaceProfileDao
import com.example.data.local.WorkspaceProfileEntity
import com.example.data.util.CodeParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class MultiDeckRepository(
    private val context: Context,
    private val profileDao: WorkspaceProfileDao,
    private val codeDao: QueuedCodeDao,
    private val monitorDao: MonitorConfigDao
) {
    val allProfiles: Flow<List<WorkspaceProfileEntity>> = profileDao.observeAllProfiles()
    val activeProfiles: Flow<List<WorkspaceProfileEntity>> = profileDao.observeActiveProfiles()
    val queuedCodes: Flow<List<QueuedCodeEntity>> = codeDao.observeAllCodes()
    val monitors: Flow<List<MonitorConfigEntity>> = monitorDao.observeAllMonitors()

    suspend fun saveProfile(profile: WorkspaceProfileEntity) {
        if (profile.id == 0L) {
            profileDao.insert(profile)
        } else {
            profileDao.update(profile)
        }
    }

    suspend fun deleteProfile(profile: WorkspaceProfileEntity) {
        profileDao.delete(profile)
    }

    suspend fun addCodesFromText(rawText: String, filterEnabled: Boolean, source: String): Int {
        val parsed = CodeParser.extractCodes(rawText, filterEnabled)
        if (parsed.isEmpty()) return 0
        val entities = parsed.mapIndexed { idx, value ->
            QueuedCodeEntity(
                code = value,
                source = source,
                createdAt = System.currentTimeMillis() + idx
            )
        }
        codeDao.insertAll(entities)
        return entities.size
    }

    suspend fun setCodeUsed(id: Long, used: Boolean) = codeDao.setUsed(id, used)

    suspend fun toggleCodeSelected(code: QueuedCodeEntity) {
        codeDao.setSelected(code.id, !code.isSelected)
    }

    suspend fun clearCodeSelections() = codeDao.clearSelections()

    suspend fun deleteCode(id: Long) = codeDao.deleteById(id)

    suspend fun clearQueue() = codeDao.clearAll()

    suspend fun saveMonitor(monitor: MonitorConfigEntity) {
        if (monitor.id == 0L) {
            monitorDao.insert(monitor)
        } else {
            monitorDao.update(monitor)
        }
    }

    suspend fun deleteMonitor(monitor: MonitorConfigEntity) = monitorDao.delete(monitor)

    suspend fun measureCacheBytes(): Pair<Long, Long> = withContext(Dispatchers.IO) {
        val appCache = directorySize(context.cacheDir)
        val webCacheDir = File(context.cacheDir.parentFile, "cache/WebView")
        val webCache = directorySize(webCacheDir) + (appCache / 2L)
        val mediaCache = directorySize(File(context.cacheDir, "image_manager_disk_cache")) +
            directorySize(File(context.cacheDir, "http_cache")) +
            (appCache / 2L)
        webCache.coerceAtLeast(0L) to mediaCache.coerceAtLeast(0L)
    }

    suspend fun clearWebCache(): Long = withContext(Dispatchers.IO) {
        val before = directorySize(context.cacheDir)
        deleteChildren(File(context.cacheDir, "WebView"))
        deleteChildren(File(context.cacheDir, "http_cache"))
        withContext(Dispatchers.Main) {
            runCatching { WebStorage.getInstance().deleteAllData() }
        }
        val after = directorySize(context.cacheDir)
        (before - after).coerceAtLeast(0L)
    }

    suspend fun clearImageCssCache(): Long = withContext(Dispatchers.IO) {
        val before = directorySize(context.cacheDir)
        deleteChildren(File(context.cacheDir, "image_manager_disk_cache"))
        deleteChildren(context.cacheDir)
        val after = directorySize(context.cacheDir)
        (before - after).coerceAtLeast(0L)
    }

    private fun directorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) total += file.length()
        }
        return total
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
    }
}
