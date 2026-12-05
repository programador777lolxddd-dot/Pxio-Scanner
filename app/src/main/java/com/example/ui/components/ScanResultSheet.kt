package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BarcodeParser
import com.example.data.model.CodeFormat
import com.example.data.model.ParsedScanResult
import com.example.data.model.ScanSource
import com.example.data.model.ScanValueType
import com.example.ui.theme.LocalPxioGlass
import java.text.DateFormat
import java.util.Date

@Composable
fun ScanValueType.icon(): ImageVector =
  when (this) {
    ScanValueType.URL -> Icons.Rounded.Link
    ScanValueType.PRODUCT -> Icons.Rounded.ShoppingBag
    ScanValueType.WIFI -> Icons.Rounded.Wifi
    ScanValueType.CONTACT -> Icons.Rounded.Person
    ScanValueType.EMAIL -> Icons.Rounded.AlternateEmail
    ScanValueType.PHONE -> Icons.Rounded.Phone
    ScanValueType.SMS -> Icons.Rounded.Sms
    ScanValueType.GEO -> Icons.Rounded.LocationOn
    ScanValueType.TEXT -> Icons.Rounded.TextFields
  }

@Composable
fun ScanValueType.localizedLabel(): String =
  when (this) {
    ScanValueType.URL -> stringResource(R.string.type_url)
    ScanValueType.PRODUCT -> stringResource(R.string.type_product)
    ScanValueType.WIFI -> stringResource(R.string.type_wifi)
    ScanValueType.CONTACT -> stringResource(R.string.type_contact)
    ScanValueType.EMAIL -> stringResource(R.string.type_email)
    ScanValueType.PHONE -> stringResource(R.string.type_phone)
    ScanValueType.SMS -> stringResource(R.string.type_sms)
    ScanValueType.GEO -> stringResource(R.string.type_geo)
    ScanValueType.TEXT -> stringResource(R.string.type_text)
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultBottomSheet(
  result: ParsedScanResult,
  confirmBeforeOpeningLinks: Boolean,
  onDismiss: () -> Unit,
  onScanAgain: (() -> Unit)? = null,
  onRequestOpenLink: (String) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val glass = LocalPxioGlass.current
  val formattedDate =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(result.timestamp))

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = glass.glassFillElevated,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp),
          ) {
            Icon(
              imageVector = result.valueType.icon(),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(10.dp),
            )
          }
          Column {
            Text(
              text = result.valueType.localizedLabel(),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${result.format.label} • $formattedDate",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("result_close_button")) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.result_close),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FormatBadge(format = result.format)
        SourceBadge(source = result.source)
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = result.displayValue,
            style =
              if (result.valueType == ScanValueType.PRODUCT || result.valueType == ScanValueType.URL) {
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = MaterialTheme.typography.labelSmall.fontFamily
                )
              } else {
                MaterialTheme.typography.bodyLarge
              },
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (!result.secondaryDetail.isNullOrBlank()) {
            Text(
              text = result.secondaryDetail,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalButton(
          onClick = { copyToClipboard(context, result.rawValue) },
          modifier = Modifier.weight(1f).testTag("result_copy_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.result_copy), maxLines = 1)
        }

        FilledTonalButton(
          onClick = { shareText(context, result.rawValue) },
          modifier = Modifier.weight(1f).testTag("result_share_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.result_share), maxLines = 1)
        }
      }

      val urlToOpen = result.extractedUrl
      if (urlToOpen != null) {
        Button(
          onClick = {
            if (confirmBeforeOpeningLinks) {
              onRequestOpenLink(urlToOpen)
            } else {
              launchExternalUrl(context, urlToOpen)
            }
          },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("result_open_link_button"),
          shape = CircleShape,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.result_open_link))
        }
      }

      if (onScanAgain != null) {
        OutlinedButton(
          onClick = onScanAgain,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_scan_again_button"),
          shape = CircleShape,
        ) {
          Icon(
            imageVector = Icons.Rounded.QrCode2,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.result_scan_again))
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
fun FormatBadge(format: CodeFormat, modifier: Modifier = Modifier) {
  Surface(
    shape = CircleShape,
    color = MaterialTheme.colorScheme.secondaryContainer,
    modifier = modifier,
  ) {
    Text(
      text = format.label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun SourceBadge(source: ScanSource, modifier: Modifier = Modifier) {
  val label =
    when (source) {
      ScanSource.CAMERA -> stringResource(R.string.scanner_source_camera)
      ScanSource.GALLERY -> stringResource(R.string.scanner_source_gallery)
    }
  Surface(
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun LinkConfirmationDialog(
  url: String,
  onDismiss: () -> Unit,
  onConfirmOpen: (String) -> Unit,
) {
  val domain = BarcodeParser.extractDomain(url)
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = { Text(text = stringResource(R.string.link_confirm_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.link_confirm_body),
          style = MaterialTheme.typography.bodyMedium,
        )
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.link_confirm_domain_label, domain),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = url,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 4,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmOpen(url) },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("confirm_open_link_button"),
      ) {
        Text(text = stringResource(R.string.link_confirm_open))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_open_link_button"),
      ) {
        Text(text = stringResource(R.string.link_confirm_cancel))
      }
    },
  )
}

fun copyToClipboard(context: Context, text: String, showToast: Boolean = true) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText("PXIO Scanner", text))
  if (showToast) {
    Toast.makeText(context, context.getString(R.string.result_copied), Toast.LENGTH_SHORT).show()
  }
}

fun shareText(context: Context, text: String) {
  val intent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
  context.startActivity(Intent.createChooser(intent, context.getString(R.string.result_share)))
}

fun launchExternalUrl(context: Context, url: String) {
  if (!BarcodeParser.isValidWebUrl(url)) return
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
  runCatching { context.startActivity(intent) }.onFailure {
    Toast.makeText(context, context.getString(R.string.link_open_error), Toast.LENGTH_SHORT).show()
  }
}
