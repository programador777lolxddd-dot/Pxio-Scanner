package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.TorchState
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.CameraPermissionCard
import com.example.ui.components.HudGlassIconButton
import com.example.ui.components.SkeletonCameraBackdrop
import com.example.ui.theme.HudGlassBorder
import com.example.ui.theme.HudGlassFill
import com.example.ui.theme.LocalPxioGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("ClickableViewAccessibility")
@Composable
fun CameraScreen(
  lastCapturedPhotoUri: Uri?,
  hapticFeedbackEnabled: Boolean,
  bottomContentPadding: PaddingValues,
  onPhotoCaptured: (Uri) -> Unit,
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
    CameraPermissionCard(
      shouldShowRationale = shouldShowRationale,
      hasRequestedOnce = hasRequestedOnce,
      onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
      modifier = modifier.padding(bottomContentPadding),
    )
    return
  }

  var isBackCamera by remember { mutableStateOf(true) }
  var showGrid by remember { mutableStateOf(false) }
  var torchEnabled by remember { mutableStateOf(false) }
  var hasFlashUnit by remember { mutableStateOf(false) }
  var zoomRatio by remember { mutableFloatStateOf(1f) }
  var maxZoomRatio by remember { mutableFloatStateOf(4f) }
  var isCapturing by remember { mutableStateOf(false) }
  var showShutterFlash by remember { mutableStateOf(false) }
  var previewPhotoUri by remember { mutableStateOf<Uri?>(null) }
  var focusTapOffset by remember { mutableStateOf<Offset?>(null) }
  var isCameraReady by remember { mutableStateOf(false) }
  var lensFacingNonce by remember { mutableIntStateOf(0) }

  val cameraController =
    remember(context) {
      LifecycleCameraController(context).apply {
        setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        imageCaptureMode = ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        isTapToFocusEnabled = true
        isPinchToZoomEnabled = true
      }
    }

  DisposableEffect(lifecycleOwner, cameraController, isBackCamera) {
    cameraController.cameraSelector =
      if (isBackCamera) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
    cameraController.bindToLifecycle(lifecycleOwner)
    isCameraReady = true

    val torchObserver = Observer<Int> { state -> torchEnabled = state == TorchState.ON }
    val zoomObserver =
      Observer<androidx.camera.core.ZoomState> { state ->
        zoomRatio = state.zoomRatio
        maxZoomRatio = state.maxZoomRatio.coerceAtLeast(1f)
      }

    cameraController.torchState.observe(lifecycleOwner, torchObserver)
    cameraController.zoomState.observe(lifecycleOwner, zoomObserver)
    cameraController.initializationFuture.addListener(
      {
        hasFlashUnit = cameraController.cameraInfo?.hasFlashUnit() == true
        if (!hasFlashUnit) {
          torchEnabled = false
        }
      },
      ContextCompat.getMainExecutor(context),
    )

    onDispose {
      cameraController.torchState.removeObserver(torchObserver)
      cameraController.zoomState.removeObserver(zoomObserver)
      cameraController.enableTorch(false)
      cameraController.unbind()
    }
  }

  val focusReticleScale = remember { Animatable(1.35f) }
  LaunchedEffect(focusTapOffset) {
    if (focusTapOffset != null) {
      focusReticleScale.snapTo(1.4f)
      focusReticleScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      )
      delay(1100)
      focusTapOffset = null
    }
  }

  val shutterButtonScale by
    animateFloatAsState(
      targetValue = if (isCapturing) 0.86f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "shutter_scale",
    )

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
            if (event.action == MotionEvent.ACTION_UP) {
              focusTapOffset = Offset(event.x, event.y)
            }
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

    // Optional Rule of Thirds Grid
    if (showGrid) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 1.dp.toPx()
        val lineColor = Color.White.copy(alpha = 0.28f)
        for (i in 1..2) {
          val x = size.width * (i / 3f)
          val y = size.height * (i / 3f)
          drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = stroke)
          drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
        }
      }
    }

    // Animated Tap-to-Focus Reticle
    focusTapOffset?.let { tap ->
      val reticleSize = 68.dp
      val halfPx = with(LocalDensity.current) { (reticleSize / 2).toPx() }
      Box(
        modifier =
          Modifier.offset {
              IntOffset((tap.x - halfPx).roundToInt(), (tap.y - halfPx).roundToInt())
            }
            .size(reticleSize)
            .scale(focusReticleScale.value)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(
            color = Color(0xFF38BDF8),
            style = Stroke(width = 2.dp.toPx()),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 3.dp.toPx(),
          )
        }
      }
    }

    // Shutter Flash Feedback
    AnimatedVisibility(
      visible = showShutterFlash,
      enter = fadeIn(tween(60)),
      exit = fadeOut(tween(180)),
    ) {
      Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.55f)))
    }

    // Top HUD Controls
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
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.camera_title),
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
          )
          Surface(
            shape = CircleShape,
            color = Color(0x3838BDF8),
          ) {
            Text(
              text = stringResource(R.string.camera_res_badge),
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF7DD3FC),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HudGlassIconButton(
          onClick = { showGrid = !showGrid },
          icon = if (showGrid) Icons.Rounded.GridOn else Icons.Rounded.GridOff,
          contentDescription = stringResource(R.string.camera_grid_toggle_cd),
          active = showGrid,
          modifier = Modifier.testTag("camera_grid_button"),
        )
        HudGlassIconButton(
          onClick = {
            val next = !torchEnabled
            cameraController.enableTorch(next)
          },
          icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
          contentDescription =
            stringResource(
              if (torchEnabled) R.string.camera_torch_on_cd else R.string.camera_torch_off_cd
            ),
          active = torchEnabled,
          enabled = hasFlashUnit && isBackCamera,
          modifier = Modifier.testTag("camera_torch_button"),
        )
      }
    }

    // Bottom Camera Controls
    Column(
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(bottomContentPadding)
          .padding(horizontal = 24.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Zoom Quick Pills
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val zoomOptions = buildList {
          add(1f)
          if (maxZoomRatio >= 2f) add(2f)
          if (maxZoomRatio >= 3f) add(3f)
        }
        zoomOptions.forEach { targetZoom ->
          val selected = kotlin.math.abs(zoomRatio - targetZoom) < 0.25f
          Surface(
            onClick = { cameraController.setZoomRatio(targetZoom) },
            shape = CircleShape,
            color = if (selected) Color(0xD938BDF8) else HudGlassFill,
            border = BorderStroke(1.dp, HudGlassBorder),
          ) {
            Text(
              text = stringResource(R.string.camera_zoom_label, targetZoom),
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) Color(0xFF04263A) else Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      // Main Capture Row: Thumbnail | Shutter | Switch Camera
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Last photo preview button
        Box(
          modifier =
            Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(HudGlassFill)
              .border(1.5.dp, HudGlassBorder, CircleShape)
              .clickable(enabled = lastCapturedPhotoUri != null) {
                previewPhotoUri = lastCapturedPhotoUri
              }
              .testTag("camera_last_photo_button"),
          contentAlignment = Alignment.Center,
        ) {
          if (lastCapturedPhotoUri != null) {
            AsyncImage(
              model = lastCapturedPhotoUri,
              contentDescription = stringResource(R.string.camera_last_photo_cd),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Photo,
              contentDescription = stringResource(R.string.camera_last_photo_cd),
              tint = Color.White.copy(alpha = 0.65f),
              modifier = Modifier.size(24.dp),
            )
          }
        }

        // High-Resolution Shutter Button
        Box(
          modifier =
            Modifier
              .size(80.dp)
              .scale(shutterButtonScale)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.18f))
              .border(3.dp, Color.White, CircleShape)
              .clickable(enabled = !isCapturing) {
                isCapturing = true
                if (hapticFeedbackEnabled) {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                coroutineScope.launch {
                  showShutterFlash = true
                  delay(120)
                  showShutterFlash = false
                }
                captureHighResPhoto(
                  context = context,
                  cameraController = cameraController,
                  onSuccess = { savedUri ->
                    isCapturing = false
                    onPhotoCaptured(savedUri)
                    Toast.makeText(
                        context,
                        context.getString(R.string.camera_photo_saved),
                        Toast.LENGTH_SHORT,
                      )
                      .show()
                  },
                  onError = { errorMsg ->
                    isCapturing = false
                    Toast.makeText(
                        context,
                        context.getString(R.string.camera_photo_error, errorMsg),
                        Toast.LENGTH_SHORT,
                      )
                      .show()
                  },
                )
              }
              .testTag("camera_shutter_button"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(Color.White)
          )
        }

        // Lens Switcher
        HudGlassIconButton(
          onClick = {
            torchEnabled = false
            isBackCamera = !isBackCamera
            lensFacingNonce++
          },
          icon = Icons.Rounded.Cameraswitch,
          contentDescription = stringResource(R.string.camera_switch_lens_cd),
          size = 54.dp,
          modifier = Modifier.testTag("camera_switch_lens_button"),
        )
      }

      Text(
        text = stringResource(R.string.camera_focus_hint),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.72f),
      )
    }
  }

  previewPhotoUri?.let { uri ->
    CapturedPhotoPreviewDialog(
      photoUri = uri,
      onDismiss = { previewPhotoUri = null },
      onShare = {
        val shareIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        context.startActivity(
          Intent.createChooser(shareIntent, context.getString(R.string.camera_preview_share))
        )
      },
    )
  }
}

@Composable
private fun CapturedPhotoPreviewDialog(
  photoUri: Uri,
  onDismiss: () -> Unit,
  onShare: () -> Unit,
) {
  val glass = LocalPxioGlass.current
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = glass.glassFillElevated,
      border = BorderStroke(1.dp, glass.borderHighlight),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.camera_preview_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.camera_preview_close),
            )
          }
        }

        AsyncImage(
          model = photoUri,
          contentDescription = stringResource(R.string.camera_preview_title),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(20.dp)),
        )

        Button(
          onClick = onShare,
          shape = CircleShape,
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.camera_preview_share))
        }
      }
    }
  }
}

private fun captureHighResPhoto(
  context: Context,
  cameraController: LifecycleCameraController,
  onSuccess: (Uri) -> Unit,
  onError: (String) -> Unit,
) {
  val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
  val fileName = "PXIO_$timestamp.jpg"
  val contentValues =
    ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
      put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        put(
          MediaStore.Images.Media.RELATIVE_PATH,
          "${Environment.DIRECTORY_PICTURES}/PXIO Scanner",
        )
      }
    }

  val outputOptions =
    ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues,
      )
      .build()

  cameraController.takePicture(
    outputOptions,
    ContextCompat.getMainExecutor(context),
    object : ImageCapture.OnImageSavedCallback {
      override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
        val savedUri = outputFileResults.savedUri
        if (savedUri != null) {
          onSuccess(savedUri)
        } else {
          onError("Missing MediaStore URI")
        }
      }

      override fun onError(exception: ImageCaptureException) {
        onError(exception.message ?: "Capture failed")
      }
    },
  )
}
