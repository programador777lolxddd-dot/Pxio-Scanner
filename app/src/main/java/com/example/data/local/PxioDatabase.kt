package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ScanRecordEntity::class], version = 1, exportSchema = false)
abstract class PxioDatabase : RoomDatabase() {
  abstract fun scanHistoryDao(): ScanHistoryDao

  companion object {
    @Volatile private var INSTANCE: PxioDatabase? = null

    fun getInstance(context: Context): PxioDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                PxioDatabase::class.java,
                "pxio_scanner.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
