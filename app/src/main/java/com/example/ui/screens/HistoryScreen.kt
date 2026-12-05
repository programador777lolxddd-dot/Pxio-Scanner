package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ScanRecordEntity
import com.example.data.model.AppSettings
import com.example.data.model.ParsedScanResult
import com.example.ui.components.FormatBadge
import com.example.ui.components.LinkConfirmationDialog
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ScanResultBottomSheet
import com.example.ui.components.SkeletonHistoryList
import com.example.ui.components.SourceBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.components.icon
import com.example.ui.components.launchExternalUrl
import com.example.ui.viewmodel.HistoryFilter
import com.example.ui.viewmodel.HistoryUiState
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(
  historyState: HistoryUiState,
  settings: AppSettings,
  bottomContentPadding: PaddingValues,
  onSearchQueryChange: (String) -> Unit,
  onFilterChange: (HistoryFilter) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedRecord by remember { mutableStateOf<ScanRecordEntity?>(null) }
  var pendingLinkUrl by remember { mutableStateOf<String?>(null) }
  var showClearConfirm by remember { mutableStateOf(false) }

  LiquidGlassBackdrop(modifier = modifier) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .widthIn(max = 720.dp)
          .align(Alignment.TopCenter)
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      // Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          if (historyState is HistoryUiState.Success) {
            Text(
              text = stringResource(R.string.history_count_label, historyState.allCount),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (historyState is HistoryUiState.Success && historyState.allCount > 0) {
          TextButton(
            onClick = { showClearConfirm = true },
            modifier = Modifier.testTag("history_clear_all_button"),
          ) {
            Text(
              text = stringResource(R.string.history_clear_all),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      when (historyState) {
        HistoryUiState.Loading -> {
          SkeletonHistoryList(modifier = Modifier.padding(top = 8.dp))
        }
        is HistoryUiState.Success -> {
          // Search Bar
          OutlinedTextField(
            value = historyState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
              Text(
                text = stringResource(R.string.history_search_hint),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
            },
            trailingIcon = {
              AnimatedVisibility(
                visible = historyState.searchQuery.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
              ) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.result_close),
                  )
                }
              }
            },
            singleLine = true,
            shape = CircleShape,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
              ),
            modifier = Modifier.fillMaxWidth().testTag("history_search_input"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Filter Chips
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val filters =
              listOf(
                HistoryFilter.ALL to R.string.history_filter_all,
                HistoryFilter.QR to R.string.history_filter_qr,
                HistoryFilter.BARCODE to R.string.history_filter_barcode,
                HistoryFilter.LINKS to R.string.history_filter_links,
              )
            filters.forEach { (filter, labelRes) ->
              FilterChip(
                selected = historyState.selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(text = stringResource(labelRes)) },
                shape = CircleShape,
                modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (historyState.allCount == 0) {
            EmptyHistoryState(
              title = stringResource(R.string.history_empty_title),
              body = stringResource(R.string.history_empty_body),
              modifier = Modifier.fillMaxSize().padding(bottomContentPadding),
            )
          } else if (historyState.filteredItems.isEmpty()) {
            EmptyHistoryState(
              title = stringResource(R.string.history_no_matches_title),
              body = stringResource(R.string.history_no_matches_body),
              modifier = Modifier.fillMaxSize().padding(bottomContentPadding),
            )
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding =
                PaddingValues(
                  top = 4.dp,
                  bottom = bottomContentPadding.calculateBottomPadding() + 16.dp,
                ),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(items = historyState.filteredItems, key = { it.id }) { item ->
                HistoryItemCard(
                  record = item,
                  onClick = { selectedRecord = item },
                  onCopy = { copyToClipboard(context, item.rawValue) },
                  onOpenLink = { url ->
                    if (settings.confirmBeforeOpeningLinks) {
                      pendingLinkUrl = url
                    } else {
                      launchExternalUrl(context, url)
                    }
                  },
                  onDelete = { onDeleteItem(item.id) },
                )
              }
            }
          }
        }
      }
    }
  }

  selectedRecord?.let { record ->
    val parsed =
      ParsedScanResult(
        rawValue = record.rawValue,
        displayValue = record.displayValue,
        format = record.format,
        valueType = record.valueType,
        source = record.source,
        extractedUrl = record.extractedUrl,
        secondaryDetail = record.secondaryDetail,
        timestamp = record.timestamp,
      )
    ScanResultBottomSheet(
      result = parsed,
      confirmBeforeOpeningLinks = settings.confirmBeforeOpeningLinks,
      onDismiss = { selectedRecord = null },
      onRequestOpenLink = { url -> pendingLinkUrl = url },
    )
  }

  pendingLinkUrl?.let { url ->
    LinkConfirmationDialog(
      url = url,
      onDismiss = { pendingLinkUrl = null },
      onConfirmOpen = { confirmed ->
        pendingLinkUrl = null
        launchExternalUrl(context, confirmed)
      },
    )
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text(text = stringResource(R.string.history_clear_confirm_title)) },
      text = { Text(text = stringResource(R.string.history_clear_confirm_body)) },
      confirmButton = {
        Button(
          onClick = {
            showClearConfirm = false
            onClearAll()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("history_confirm_clear_button"),
        ) {
          Text(text = stringResource(R.string.history_clear_confirm_button))
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text(text = stringResource(R.string.history_cancel))
        }
      },
    )
  }
}

@Composable
private fun HistoryItemCard(
  record: ScanRecordEntity,
  onClick: () -> Unit,
  onCopy: () -> Unit,
  onOpenLink: (String) -> Unit,
  onDelete: () -> Unit,
) {
  val formattedDate =
    remember(record.timestamp) {
      DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(record.timestamp))
    }

  LiquidGlassCard(
    shape = RoundedCornerShape(22.dp),
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("history_item_${record.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(42.dp),
        ) {
          Icon(
            imageVector = record.valueType.icon(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(10.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = record.displayValue,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FormatBadge(format = record.format)
          SourceBadge(source = record.source)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (!record.extractedUrl.isNullOrBlank()) {
            IconButton(
              onClick = { onOpenLink(record.extractedUrl) },
              modifier = Modifier.testTag("history_open_link_${record.id}"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = stringResource(R.string.result_open_link),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          IconButton(
            onClick = onCopy,
            modifier = Modifier.testTag("history_copy_${record.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = stringResource(R.string.result_copy),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("history_delete_${record.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.history_delete_cd),
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyHistoryState(
  title: String,
  body: String,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    LiquidGlassCard(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(58.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
