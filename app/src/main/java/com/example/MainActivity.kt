package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PxioDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppLanguage
import com.example.data.repository.ScanRepository
import com.example.data.repository.SettingsRepository
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassNavRail
import com.example.ui.components.NavDestinationItem
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PxioScannerTheme
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

object PxioRoutes {
  const val CAMERA = "camera"
  const val SCANNER = "scanner"
  const val HISTORY = "history"
  const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = PxioDatabase.getInstance(applicationContext)
    val scanRepository = ScanRepository(database.scanHistoryDao())
    val settingsRepository = SettingsRepository(SettingsDataStore(applicationContext))

    setContent {
      val viewModel: MainViewModel =
        viewModel(factory = MainViewModel.Factory(scanRepository, settingsRepository))
      val settings by viewModel.settings.collectAsStateWithLifecycle()

      val baseContext = LocalContext.current
      val localizedContext = rememberLocalizedContext(baseContext, settings.language)

      CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
      ) {
        PxioScannerTheme(themeMode = settings.themeMode) {
          PxioScannerApp(viewModel = viewModel)
        }
      }
    }
  }
}

@Composable
private fun rememberLocalizedContext(baseContext: Context, language: AppLanguage): Context {
  val tag = language.tag ?: return baseContext
  return remember(baseContext, tag) {
    val locale = Locale.forLanguageTag(tag)
    val config = Configuration(baseContext.resources.configuration)
    config.setLocale(locale)
    baseContext.createConfigurationContext(config)
  }
}

@Composable
fun PxioScannerApp(viewModel: MainViewModel) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: PxioRoutes.SCANNER

  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val historyState by viewModel.historyUiState.collectAsStateWithLifecycle()
  val lastCapturedPhotoUri by viewModel.lastCapturedPhotoUri.collectAsStateWithLifecycle()

  val navItems =
    listOf(
      NavDestinationItem(
        route = PxioRoutes.CAMERA,
        label = stringResource(R.string.nav_camera),
        selectedIcon = Icons.Rounded.PhotoCamera,
        unselectedIcon = Icons.Outlined.PhotoCamera,
        testTag = "nav_camera",
      ),
      NavDestinationItem(
        route = PxioRoutes.SCANNER,
        label = stringResource(R.string.nav_scanner),
        selectedIcon = Icons.Rounded.QrCodeScanner,
        unselectedIcon = Icons.Outlined.QrCodeScanner,
        testTag = "nav_scanner",
      ),
      NavDestinationItem(
        route = PxioRoutes.HISTORY,
        label = stringResource(R.string.nav_history),
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history",
      ),
      NavDestinationItem(
        route = PxioRoutes.SETTINGS,
        label = stringResource(R.string.nav_settings),
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
      ),
    )

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val overDarkCamera = currentRoute == PxioRoutes.CAMERA || currentRoute == PxioRoutes.SCANNER

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp
    val navBarInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding =
      if (useNavRail) PaddingValues(bottom = navBarInsetBottom)
      else PaddingValues(bottom = navBarInsetBottom + 86.dp)

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail) {
        LiquidGlassNavRail(
          items = navItems,
          currentRoute = currentRoute,
          onNavigate = ::navigateToTab,
        )
      }

      Box(modifier = Modifier.weight(1f).fillMaxSize()) {
        NavHost(
          navController = navController,
          startDestination = PxioRoutes.SCANNER,
          modifier = Modifier.fillMaxSize(),
        ) {
          composable(PxioRoutes.CAMERA) {
            CameraScreen(
              lastCapturedPhotoUri = lastCapturedPhotoUri,
              hapticFeedbackEnabled = settings.hapticFeedback,
              bottomContentPadding = bottomPadding,
              onPhotoCaptured = { uri -> viewModel.setLastCapturedPhotoUri(uri) },
            )
          }

          composable(PxioRoutes.SCANNER) {
            ScannerScreen(
              settings = settings,
              bottomContentPadding = bottomPadding,
              onCodeScanned = { result -> viewModel.saveScanIfEnabled(result) },
            )
          }

          composable(PxioRoutes.HISTORY) {
            HistoryScreen(
              historyState = historyState,
              settings = settings,
              bottomContentPadding = bottomPadding,
              onSearchQueryChange = viewModel::setSearchQuery,
              onFilterChange = viewModel::setFilter,
              onDeleteItem = viewModel::deleteScan,
              onClearAll = viewModel::clearHistory,
            )
          }

          composable(PxioRoutes.SETTINGS) {
            SettingsScreen(
              settings = settings,
              versionName = BuildConfig.VERSION_NAME,
              bottomContentPadding = bottomPadding,
              onThemeModeChange = viewModel::updateThemeMode,
              onLanguageChange = viewModel::updateLanguage,
              onConfirmLinksChange = viewModel::updateConfirmBeforeOpeningLinks,
              onAutoCopyChange = viewModel::updateAutoCopyOnScan,
              onHapticsChange = viewModel::updateHapticFeedback,
              onSaveHistoryChange = viewModel::updateSaveHistory,
              onClearHistory = viewModel::clearHistory,
            )
          }
        }

        if (!useNavRail) {
          LiquidGlassBottomBar(
            items = navItems,
            currentRoute = currentRoute,
            onNavigate = ::navigateToTab,
            overDarkCamera = overDarkCamera,
            modifier = Modifier.align(Alignment.BottomCenter),
          )
        }
      }
    }
  }
}
