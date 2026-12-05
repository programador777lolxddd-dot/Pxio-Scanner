package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PxioDatabase
import com.example.data.model.BarcodeParser
import com.example.data.model.CodeFormat
import com.example.data.model.ParsedScanResult
import com.example.data.model.ScanSource
import com.example.data.model.ScanValueType
import com.example.data.repository.ScanRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScanModelsAndRepositoryTest {

  private lateinit var database: PxioDatabase
  private lateinit var repository: ScanRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PxioDatabase::class.java).allowMainThreadQueries().build()
    repository = ScanRepository(database.scanHistoryDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `url validation accepts http and https and rejects unsafe schemes`() {
    assertTrue(BarcodeParser.isValidWebUrl("https://pxio.top/docs"))
    assertTrue(BarcodeParser.isValidWebUrl("http://example.com"))
    assertFalse(BarcodeParser.isValidWebUrl("javascript:alert(1)"))
    assertFalse(BarcodeParser.isValidWebUrl("file:///etc/passwd"))
    assertFalse(BarcodeParser.isValidWebUrl("not a url"))
    assertEquals("pxio.top", BarcodeParser.extractDomain("https://pxio.top/scanner?id=1"))
    assertNull(BarcodeParser.extractWebUrl("7501055300075"))
  }

  @Test
  fun `product barcode formats are classified correctly`() {
    assertTrue(BarcodeParser.isProductBarcode(CodeFormat.EAN_13))
    assertTrue(BarcodeParser.isProductBarcode(CodeFormat.UPC_A))
    assertFalse(BarcodeParser.isProductBarcode(CodeFormat.QR_CODE))
  }

  @Test
  fun `scan repository inserts queries deletes and clears history`() = runTest {
    val qrResult =
      ParsedScanResult(
        rawValue = "https://pxio.top",
        displayValue = "https://pxio.top",
        format = CodeFormat.QR_CODE,
        valueType = ScanValueType.URL,
        source = ScanSource.CAMERA,
        extractedUrl = "https://pxio.top",
        timestamp = 1000L,
      )
    val productResult =
      ParsedScanResult(
        rawValue = "7501055300075",
        displayValue = "7501055300075",
        format = CodeFormat.EAN_13,
        valueType = ScanValueType.PRODUCT,
        source = ScanSource.GALLERY,
        timestamp = 2000L,
      )

    val id1 = repository.saveScan(qrResult)
    repository.saveScan(productResult)

    val items = repository.scanHistory.first()
    assertEquals(2, items.size)
    // Ordered DESC by timestamp
    assertEquals("7501055300075", items[0].rawValue)
    assertEquals("https://pxio.top", items[1].rawValue)

    repository.deleteScan(id1)
    assertEquals(1, repository.scanHistory.first().size)

    repository.clearAll()
    assertTrue(repository.scanHistory.first().isEmpty())
  }
}
