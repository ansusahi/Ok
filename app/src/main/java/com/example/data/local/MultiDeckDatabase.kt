package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        WorkspaceProfileEntity::class,
        QueuedCodeEntity::class,
        MonitorConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MultiDeckDatabase : RoomDatabase() {
    abstract fun profileDao(): WorkspaceProfileDao
    abstract fun codeDao(): QueuedCodeDao
    abstract fun monitorDao(): MonitorConfigDao

    companion object {
        @Volatile
        private var INSTANCE: MultiDeckDatabase? = null

        fun getInstance(context: Context): MultiDeckDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MultiDeckDatabase {
            lateinit var database: MultiDeckDatabase
            database = Room.databaseBuilder(
                context,
                MultiDeckDatabase::class.java,
                "multideck.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            seedInitialProfiles(database.profileDao())
                        }
                    }
                })
                .build()
            return database
        }

        suspend fun seedInitialProfiles(dao: WorkspaceProfileDao) {
            if (dao.count() == 0) {
                dao.insertAll(
                    listOf(
                        WorkspaceProfileEntity(
                            name = "Peldo",
                            tag = "Slot A",
                            trackedAmount = "15.00",
                            homeUrl = "",
                            giftUrl = "",
                            activityUrl = "",
                            accountUrl = "",
                            isActiveInDeck = true,
                            accentIndex = 0,
                            sortOrder = 0
                        ),
                        WorkspaceProfileEntity(
                            name = "Jalwa",
                            tag = "Slot B",
                            trackedAmount = "15.00",
                            homeUrl = "",
                            giftUrl = "",
                            activityUrl = "",
                            accountUrl = "",
                            isActiveInDeck = true,
                            accentIndex = 1,
                            sortOrder = 1
                        )
                    )
                )
            }
        }
    }
}
