package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao {
  @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
  fun getAllScans(): Flow<List<ScanRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScan(record: ScanRecordEntity): Long

  @Query("DELETE FROM scan_history WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM scan_history")
  suspend fun clearAll()
}
