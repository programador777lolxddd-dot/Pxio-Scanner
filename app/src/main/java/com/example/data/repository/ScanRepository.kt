package com.example.data.repository

import com.example.data.local.ScanHistoryDao
import com.example.data.local.ScanRecordEntity
import com.example.data.model.ParsedScanResult
import kotlinx.coroutines.flow.Flow

class ScanRepository(private val dao: ScanHistoryDao) {
  val scanHistory: Flow<List<ScanRecordEntity>> = dao.getAllScans()

  suspend fun saveScan(result: ParsedScanResult): Long {
    val entity =
      ScanRecordEntity(
        rawValue = result.rawValue,
        displayValue = result.displayValue,
        formatName = result.format.name,
        valueTypeName = result.valueType.name,
        sourceName = result.source.name,
        extractedUrl = result.extractedUrl,
        secondaryDetail = result.secondaryDetail,
        timestamp = result.timestamp,
      )
    return dao.insertScan(entity)
  }

  suspend fun deleteScan(id: Long) {
    dao.deleteById(id)
  }

  suspend fun clearAll() {
    dao.clearAll()
  }
}
