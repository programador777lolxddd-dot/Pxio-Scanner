package com.example.data.model

import android.net.Uri
import com.google.mlkit.vision.barcode.common.Barcode

enum class CodeFormat(val label: String, val isMatrix2D: Boolean) {
  QR_CODE("QR Code", true),
  EAN_13("EAN-13", false),
  EAN_8("EAN-8", false),
  UPC_A("UPC-A", false),
  UPC_E("UPC-E", false),
  CODE_128("Code 128", false),
  CODE_39("Code 39", false),
  CODE_93("Code 93", false),
  ITF("ITF", false),
  CODABAR("Codabar", false),
  DATA_MATRIX("Data Matrix", true),
  PDF417("PDF417", true),
  AZTEC("Aztec", true),
  UNKNOWN("Code", false);

  companion object {
    fun fromMlKitFormat(format: Int): CodeFormat =
      when (format) {
        Barcode.FORMAT_QR_CODE -> QR_CODE
        Barcode.FORMAT_EAN_13 -> EAN_13
        Barcode.FORMAT_EAN_8 -> EAN_8
        Barcode.FORMAT_UPC_A -> UPC_A
        Barcode.FORMAT_UPC_E -> UPC_E
        Barcode.FORMAT_CODE_128 -> CODE_128
        Barcode.FORMAT_CODE_39 -> CODE_39
        Barcode.FORMAT_CODE_93 -> CODE_93
        Barcode.FORMAT_ITF -> ITF
        Barcode.FORMAT_CODABAR -> CODABAR
        Barcode.FORMAT_DATA_MATRIX -> DATA_MATRIX
        Barcode.FORMAT_PDF417 -> PDF417
        Barcode.FORMAT_AZTEC -> AZTEC
        else -> UNKNOWN
      }
  }
}

enum class ScanValueType {
  URL,
  PRODUCT,
  WIFI,
  CONTACT,
  EMAIL,
  PHONE,
  SMS,
  GEO,
  TEXT,
}

enum class ScanSource {
  CAMERA,
  GALLERY,
}

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class AppLanguage(val tag: String?) {
  SYSTEM(null),
  ENGLISH("en"),
  SPANISH("es"),
}

data class AppSettings(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.SYSTEM,
  val confirmBeforeOpeningLinks: Boolean = true,
  val autoCopyOnScan: Boolean = false,
  val hapticFeedback: Boolean = true,
  val saveHistory: Boolean = true,
)

data class ParsedScanResult(
  val rawValue: String,
  val displayValue: String,
  val format: CodeFormat,
  val valueType: ScanValueType,
  val source: ScanSource,
  val extractedUrl: String? = null,
  val secondaryDetail: String? = null,
  val timestamp: Long = System.currentTimeMillis(),
)

object BarcodeParser {
  private val urlRegex = Regex("^(https?://)[^\\s/$.?#].[^\\s]*$", RegexOption.IGNORE_CASE)

  fun fromMlKitBarcode(barcode: Barcode, source: ScanSource): ParsedScanResult? {
    val raw = barcode.rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val format = CodeFormat.fromMlKitFormat(barcode.format)
    val display = barcode.displayValue?.trim()?.takeIf { it.isNotEmpty() } ?: raw

    val detectedUrl =
      barcode.url?.url?.trim()?.takeIf { isValidWebUrl(it) }
        ?: extractWebUrl(raw)

    val valueType =
      when {
        detectedUrl != null || barcode.valueType == Barcode.TYPE_URL -> ScanValueType.URL
        barcode.valueType == Barcode.TYPE_PRODUCT || !format.isMatrix2D && isProductBarcode(format) ->
          ScanValueType.PRODUCT
        barcode.valueType == Barcode.TYPE_WIFI -> ScanValueType.WIFI
        barcode.valueType == Barcode.TYPE_CONTACT_INFO -> ScanValueType.CONTACT
        barcode.valueType == Barcode.TYPE_EMAIL -> ScanValueType.EMAIL
        barcode.valueType == Barcode.TYPE_PHONE -> ScanValueType.PHONE
        barcode.valueType == Barcode.TYPE_SMS -> ScanValueType.SMS
        barcode.valueType == Barcode.TYPE_GEO -> ScanValueType.GEO
        else -> ScanValueType.TEXT
      }

    val secondaryDetail =
      when (valueType) {
        ScanValueType.WIFI -> {
          val ssid = barcode.wifi?.ssid?.takeIf { it.isNotBlank() }
          val pwd = barcode.wifi?.password?.takeIf { it.isNotBlank() }
          listOfNotNull(ssid?.let { "SSID: $it" }, pwd?.let { "Key: $it" }).joinToString(" • ")
            .ifBlank { null }
        }
        ScanValueType.URL -> extractDomain(detectedUrl ?: raw)
        else -> null
      }

    return ParsedScanResult(
      rawValue = raw,
      displayValue = display,
      format = format,
      valueType = valueType,
      source = source,
      extractedUrl = detectedUrl,
      secondaryDetail = secondaryDetail,
    )
  }

  fun isProductBarcode(format: CodeFormat): Boolean =
    format == CodeFormat.EAN_13 ||
      format == CodeFormat.EAN_8 ||
      format == CodeFormat.UPC_A ||
      format == CodeFormat.UPC_E

  fun isValidWebUrl(candidate: String): Boolean {
    val trimmed = candidate.trim()
    if (!urlRegex.matches(trimmed)) return false
    val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
    val scheme = uri.scheme?.lowercase()
    return (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
  }

  fun extractWebUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (isValidWebUrl(trimmed)) return trimmed
    return null
  }

  fun extractDomain(url: String): String {
    return runCatching { Uri.parse(url).host }.getOrNull()?.takeIf { it.isNotBlank() } ?: url
  }
}
