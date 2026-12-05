package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CodeFormat
import com.example.data.model.ScanSource
import com.example.data.model.ScanValueType

@Entity(tableName = "scan_history")
data class ScanRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val rawValue: String,
  val displayValue: String,
  val formatName: String,
  val valueTypeName: String,
  val sourceName: String,
  val extractedUrl: String? = null,
  val secondaryDetail: String? = null,
  val timestamp: Long = System.currentTimeMillis(),
) {
  val format: CodeFormat
    get() = runCatching { CodeFormat.valueOf(formatName) }.getOrDefault(CodeFormat.UNKNOWN)

  val valueType: ScanValueType
    get() = runCatching { ScanValueType.valueOf(valueTypeName) }.getOrDefault(ScanValueType.TEXT)

  val source: ScanSource
    get() = runCatching { ScanSource.valueOf(sourceName) }.getOrDefault(ScanSource.CAMERA)
}
