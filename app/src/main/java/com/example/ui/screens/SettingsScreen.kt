package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard

@Composable
fun SettingsScreen(
  settings: AppSettings,
  versionName: String,
  bottomContentPadding: PaddingValues,
  onThemeModeChange: (ThemeMode) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onConfirmLinksChange: (Boolean) -> Unit,
  onAutoCopyChange: (Boolean) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onSaveHistoryChange: (Boolean) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showClearConfirm by remember { mutableStateOf(false) }

  LiquidGlassBackdrop(modifier = modifier) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .widthIn(max = 720.dp)
          .align(Alignment.TopCenter)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp)
          .padding(bottom = bottomContentPadding.calculateBottomPadding() + 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )

      LiquidGlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.pxio_scanner_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)),
          )
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.settings_version_label, versionName),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Appearance Section
      SectionHeader(text = stringResource(R.string.settings_appearance_section))
      LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.settings_theme_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            val themeOptions =
              listOf(
                ThemeMode.SYSTEM to R.string.settings_theme_system,
                ThemeMode.LIGHT to R.string.settings_theme_light,
                ThemeMode.DARK to R.string.settings_theme_dark,
              )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              themeOptions.forEachIndexed { index, (mode, labelRes) ->
                SegmentedButton(
                  selected = settings.themeMode == mode,
                  onClick = { onThemeModeChange(mode) },
                  shape = SegmentedButtonDefaults.itemShape(index = index, count = themeOptions.size),
                  modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
                ) {
                  Text(
                    text = stringResource(labelRes),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.settings_language_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            val langOptions =
              listOf(
                AppLanguage.SYSTEM to R.string.settings_language_system,
                AppLanguage.ENGLISH to R.string.settings_language_en,
                AppLanguage.SPANISH to R.string.settings_language_es,
              )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              langOptions.forEachIndexed { index, (lang, labelRes) ->
                SegmentedButton(
                  selected = settings.language == lang,
                  onClick = { onLanguageChange(lang) },
                  shape = SegmentedButtonDefaults.itemShape(index = index, count = langOptions.size),
                  modifier = Modifier.testTag("settings_language_${lang.name.lowercase()}"),
                ) {
                  Text(
                    text = stringResource(labelRes),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Scanner & Safety Section
      SectionHeader(text = stringResource(R.string.settings_scanner_section))
      LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
          SettingsSwitchRow(
            icon = Icons.Rounded.Link,
            title = stringResource(R.string.settings_confirm_links_title),
            subtitle = stringResource(R.string.settings_confirm_links_desc),
            checked = settings.confirmBeforeOpeningLinks,
            onCheckedChange = onConfirmLinksChange,
            testTag = "settings_switch_confirm_links",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          SettingsSwitchRow(
            icon = Icons.Rounded.ContentCopy,
            title = stringResource(R.string.settings_auto_copy_title),
            subtitle = stringResource(R.string.settings_auto_copy_desc),
            checked = settings.autoCopyOnScan,
            onCheckedChange = onAutoCopyChange,
            testTag = "settings_switch_auto_copy",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          SettingsSwitchRow(
            icon = Icons.Rounded.Vibration,
            title = stringResource(R.string.settings_haptics_title),
            subtitle = stringResource(R.string.settings_haptics_desc),
            checked = settings.hapticFeedback,
            onCheckedChange = onHapticsChange,
            testTag = "settings_switch_haptics",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          SettingsSwitchRow(
            icon = Icons.Rounded.History,
            title = stringResource(R.string.settings_save_history_title),
            subtitle = stringResource(R.string.settings_save_history_desc),
            checked = settings.saveHistory,
            onCheckedChange = onSaveHistoryChange,
            testTag = "settings_switch_save_history",
          )
        }
      }

      // Data & Privacy Section
      SectionHeader(text = stringResource(R.string.settings_data_section))
      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth().testTag("settings_clear_history_row"),
        onClick = { showClearConfirm = true },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
            modifier = Modifier.size(40.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(9.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_clear_history_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.settings_clear_history_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true,
        shape = RoundedCornerShape(24.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(42.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(10.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.settings_privacy_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.settings_privacy_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Text(
        text = stringResource(R.string.settings_version_label, versionName),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
      )
    }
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
            onClearHistory()
            Toast.makeText(
                context,
                context.getString(R.string.settings_history_cleared),
                Toast.LENGTH_SHORT,
              )
              .show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("settings_confirm_clear_button"),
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
private fun SectionHeader(text: String) {
  Text(
    text = text.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(horizontal = 4.dp),
  )
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
