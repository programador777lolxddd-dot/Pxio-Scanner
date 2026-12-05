package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.TorchState
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.BarcodeParser
import com.example.data.model.ParsedScanResult
import com.example.data.model.ScanSource
import com.example.ui.components.CameraPermissionCard
import com.example.ui.components.HudGlassIconButton
import com.example.ui.components.HudGlassPill
import com.example.ui.components.LinkConfirmationDialog
import com.example.ui.components.ScanResultBottomSheet
import com.example.ui.components.SkeletonCameraBackdrop
import com.example.ui.components.SkeletonDecodeCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.launchExternalUrl
import com.example.ui.theme.HudGlassBorder
import com.example.ui.theme.HudGlassFill
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("ClickableViewAccessibility")
@Composable
fun ScannerScreen(
  settings: AppSettings,
  bottomContentPadding: PaddingValues,
  onCodeScanned: (ParsedScanResult) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val haptic = LocalHapticFeedback.current
  val coroutineScope = rememberCoroutineScope()

  var hasPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var hasRequestedOnce by remember { mutableStateOf(false) }

  var isDecodingGallery by remember { mutableStateOf(false) }
  var detectedResult by remember { mutableStateOf<ParsedScanResult?>(null) }
  var pendingLinkUrl by remember { mutableStateOf<String?>(null) }
  var isPaused by remember { mutableStateOf(false) }

  val barcodeScanner = remember {
    val options =
      BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
          Barcode.FORMAT_QR_CODE,
          Barcode.FORMAT_EAN_13,
          Barcode.FORMAT_EAN_8,
          Barcode.FORMAT_UPC_A,
          Barcode.FORMAT_UPC_E,
          Barcode.FORMAT_CODE_128,
          Barcode.FORMAT_CODE_39,
          Barcode.FORMAT_CODE_93,
          Barcode.FORMAT_ITF,
          Barcode.FORMAT_CODABAR,
          Barcode.FORMAT_DATA_MATRIX,
          Barcode.FORMAT_PDF417,
          Barcode.FORMAT_AZTEC,
        )
        .build()
    BarcodeScanning.getClient(options)
  }

  DisposableEffect(barcodeScanner) {
    onDispose { barcodeScanner.close() }
  }

  fun handleDecodedResult(result: ParsedScanResult) {
    if (settings.hapticFeedback) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    if (settings.autoCopyOnScan) {
      copyToClipboard(context, result.rawValue, showToast = false)
    }
    onCodeScanned(result)
    detectedResult = result
  }

  val galleryPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        isDecodingGallery = true
        coroutineScope.launch {
          val parsed =
            withContext(Dispatchers.IO) {
              runCatching {
                  val inputImage = InputImage.fromFilePath(context, uri)
                  val task = barcodeScanner.process(inputImage)
                  val barcodes = com.google.android.gms.tasks.Tasks.await(task)
                  barcodes.firstNotNullOfOrNull { barcode ->
                    BarcodeParser.fromMlKitBarcode(barcode, ScanSource.GALLERY)
                  }
                }
                .getOrNull()
            }
          isDecodingGallery = false
          if (parsed != null) {
            handleDecodedResult(parsed)
          } else {
            Toast.makeText(
                context,
                context.getString(R.string.scanner_no_code_found),
                Toast.LENGTH_SHORT,
              )
              .show()
          }
        }
      }
    }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasRequestedOnce = true
      hasPermission = granted
    }

  LaunchedEffect(Unit) {
    if (!hasPermission) {
      permissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  if (!hasPermission) {
    val activity = context as? Activity
    val shouldShowRationale =
      activity != null &&
        ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)

    Box(modifier = modifier.fillMaxSize()) {
      CameraPermissionCard(
        shouldShowRationale = shouldShowRationale,
        hasRequestedOnce = hasRequestedOnce,
        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onScanFromGallery = {
          galleryPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        modifier = Modifier.padding(bottomContentPadding),
      )

      if (isDecodingGallery) {
        Box(
          modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          SkeletonDecodeCard(
            message = stringResource(R.string.scanner_decoding_gallery),
            modifier = Modifier.widthIn(max = 420.dp),
          )
        }
      }
    }

    detectedResult?.let { result ->
      ScanResultBottomSheet(
        result = result,
        confirmBeforeOpeningLinks = settings.confirmBeforeOpeningLinks,
        onDismiss = { detectedResult = null },
        onScanAgain = { detectedResult = null },
        onRequestOpenLink = { url -> pendingLinkUrl = url },
      )
    }

    pendingLinkUrl?.let { url ->
      LinkConfirmationDialog(
        url = url,
        onDismiss = { pendingLinkUrl = null },
        onConfirmOpen = { confirmedUrl ->
          pendingLinkUrl = null
          launchExternalUrl(context, confirmedUrl)
        },
      )
    }
    return
  }

  var torchEnabled by remember { mutableStateOf(false) }
  var hasFlashUnit by remember { mutableStateOf(false) }
  var isCameraReady by remember { mutableStateOf(false) }

  val cameraController =
    remember(context) {
      LifecycleCameraController(context).apply {
        setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        isTapToFocusEnabled = true
        isPinchToZoomEnabled = true
      }
    }

  val analysisExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

  DisposableEffect(lifecycleOwner, cameraController) {
    cameraController.setImageAnalysisAnalyzer(
      analysisExecutor,
      MlKitAnalyzer(
        listOf(barcodeScanner),
        CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
        analysisExecutor,
      ) { result ->
        if (isPaused || detectedResult != null || isDecodingGallery) return@MlKitAnalyzer
        val barcodes = result?.getValue(barcodeScanner).orEmpty()
        val firstParsed =
          barcodes.firstNotNullOfOrNull { barcode ->
            BarcodeParser.fromMlKitBarcode(barcode, ScanSource.CAMERA)
          }
        if (firstParsed != null) {
          handleDecodedResult(firstParsed)
        }
      },
    )
    cameraController.bindToLifecycle(lifecycleOwner)
    isCameraReady = true

    val torchObserver = Observer<Int> { state -> torchEnabled = state == TorchState.ON }
    cameraController.torchState.observe(lifecycleOwner, torchObserver)
    cameraController.initializationFuture.addListener(
      {
        hasFlashUnit = cameraController.cameraInfo?.hasFlashUnit() == true
        if (!hasFlashUnit) torchEnabled = false
      },
      analysisExecutor,
    )

    onDispose {
      cameraController.torchState.removeObserver(torchObserver)
      cameraController.clearImageAnalysisAnalyzer()
      cameraController.enableTorch(false)
      cameraController.unbind()
    }
  }

  Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
    if (!isCameraReady) {
      SkeletonCameraBackdrop(modifier = Modifier.fillMaxSize())
    }

    AndroidView(
      factory = { ctx ->
        PreviewView(ctx).apply {
          scaleType = PreviewView.ScaleType.FILL_CENTER
          implementationMode = PreviewView.ImplementationMode.COMPATIBLE
          controller = cameraController
          setOnTouchListener { _, event ->
            event.action == MotionEvent.ACTION_DOWN
            false
          }
        }
      },
      update = { previewView ->
        if (previewView.controller !== cameraController) {
          previewView.controller = cameraController
        }
      },
      modifier = Modifier.fillMaxSize(),
    )

    // Animated Viewfinder Reticle Overlay
    ScannerViewfinderOverlay(
      isActive = !isPaused && detectedResult == null && !isDecodingGallery,
      modifier = Modifier.fillMaxSize(),
    )

    // Top Header & Torch
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = HudGlassFill,
        border = BorderStroke(1.dp, HudGlassBorder),
      ) {
        Text(
          text = stringResource(R.string.scanner_title),
          style = MaterialTheme.typography.titleSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
      }

      HudGlassIconButton(
        onClick = { cameraController.enableTorch(!torchEnabled) },
        icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
        contentDescription =
          stringResource(
            if (torchEnabled) R.string.camera_torch_on_cd else R.string.camera_torch_off_cd
          ),
        active = torchEnabled,
        enabled = hasFlashUnit,
        modifier = Modifier.testTag("scanner_torch_button"),
      )
    }

    // Bottom Scanner Controls (Gallery Import + Pause/Resume)
    Column(
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(bottomContentPadding)
          .padding(horizontal = 24.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text =
          if (isPaused) stringResource(R.string.scanner_paused)
          else stringResource(R.string.scanner_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.86f),
        textAlign = TextAlign.Center,
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HudGlassPill(
          onClick = {
            galleryPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          icon = Icons.Rounded.PhotoLibrary,
          label = stringResource(R.string.scanner_gallery_button),
          modifier = Modifier.testTag("scanner_gallery_button"),
        )

        HudGlassPill(
          onClick = { isPaused = !isPaused },
          icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
          label =
            if (isPaused) stringResource(R.string.scanner_resume)
            else stringResource(R.string.scanner_paused),
          active = isPaused,
          modifier = Modifier.testTag("scanner_pause_button"),
        )
      }
    }

    // Skeleton Loading Overlay while decoding gallery image
    AnimatedVisibility(
      visible = isDecodingGallery,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        SkeletonDecodeCard(
          message = stringResource(R.string.scanner_decoding_gallery),
          modifier = Modifier.widthIn(max = 420.dp),
        )
      }
    }
  }

  detectedResult?.let { result ->
    ScanResultBottomSheet(
      result = result,
      confirmBeforeOpeningLinks = settings.confirmBeforeOpeningLinks,
      onDismiss = { detectedResult = null },
      onScanAgain = {
        detectedResult = null
        isPaused = false
      },
      onRequestOpenLink = { url -> pendingLinkUrl = url },
    )
  }

  pendingLinkUrl?.let { url ->
    LinkConfirmationDialog(
      url = url,
      onDismiss = { pendingLinkUrl = null },
      onConfirmOpen = { confirmedUrl ->
        pendingLinkUrl = null
        launchExternalUrl(context, confirmedUrl)
      },
    )
  }
}

@Composable
private fun ScannerViewfinderOverlay(
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "laser_sweep")
  val laserProgress by
    transition.animateFloat(
      initialValue = 0.08f,
      targetValue = 0.92f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2000, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "laser_y",
    )

  Canvas(
    modifier = modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
  ) {
    val boxSize = (size.minDimension * 0.68f).coerceAtMost(310.dp.toPx())
    val left = (size.width - boxSize) / 2f
    val top = (size.height - boxSize) / 2f - 28.dp.toPx()
    val cornerRadius = 26.dp.toPx()

    // Dimmed surrounding scrim
    drawRect(color = Color(0x66040914))

    // Cutout clear window
    drawRoundRect(
      color = Color.Transparent,
      topLeft = Offset(left, top),
      size = Size(boxSize, boxSize),
      cornerRadius = CornerRadius(cornerRadius, cornerRadius),
      blendMode = BlendMode.Clear,
    )

    // Subtle frosted border around cutout
    drawRoundRect(
      color = Color.White.copy(alpha = 0.28f),
      topLeft = Offset(left, top),
      size = Size(boxSize, boxSize),
      cornerRadius = CornerRadius(cornerRadius, cornerRadius),
      style = Stroke(width = 1.2.dp.toPx()),
    )

    // Luminous corner brackets
    val bracketLen = 30.dp.toPx()
    val bracketStroke = 3.5.dp.toPx()
    val bracketColor = Color(0xFF38BDF8)
    val rect = Rect(left, top, left + boxSize, top + boxSize)

    val cornersPath =
      Path().apply {
        // Top-Left
        moveTo(rect.left, rect.top + bracketLen)
        lineTo(rect.left, rect.top + cornerRadius)
        quadraticTo(rect.left, rect.top, rect.left + cornerRadius, rect.top)
        lineTo(rect.left + bracketLen, rect.top)

        // Top-Right
        moveTo(rect.right - bracketLen, rect.top)
        lineTo(rect.right - cornerRadius, rect.top)
        quadraticTo(rect.right, rect.top, rect.right, rect.top + cornerRadius)
        lineTo(rect.right, rect.top + bracketLen)

        // Bottom-Right
        moveTo(rect.right, rect.bottom - bracketLen)
        lineTo(rect.right, rect.bottom - cornerRadius)
        quadraticTo(rect.right, rect.bottom, rect.right - cornerRadius, rect.bottom)
        lineTo(rect.right - bracketLen, rect.bottom)

        // Bottom-Left
        moveTo(rect.left + bracketLen, rect.bottom)
        lineTo(rect.left + cornerRadius, rect.bottom)
        quadraticTo(rect.left, rect.bottom, rect.left, rect.bottom - cornerRadius)
        lineTo(rect.left, rect.bottom - bracketLen)
      }

    drawPath(
      path = cornersPath,
      color = bracketColor,
      style = Stroke(width = bracketStroke, cap = StrokeCap.Round),
    )

    // Animated scanning beam
    if (isActive) {
      val beamY = top + (boxSize * laserProgress)
      drawLine(
        brush =
          Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color(0xFF38BDF8), Color(0xFF2DD4BF), Color.Transparent),
            startX = left + 16.dp.toPx(),
            endX = left + boxSize - 16.dp.toPx(),
          ),
        start = Offset(left + 16.dp.toPx(), beamY),
        end = Offset(left + boxSize - 16.dp.toPx(), beamY),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
  }
}
