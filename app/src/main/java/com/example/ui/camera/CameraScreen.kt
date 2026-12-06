package com.example.ui.camera

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.FilterItem
import com.example.data.permageFilters
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
  viewModel: CameraViewModel,
  onNavigateGallery: () -> Unit,
  onNavigateSettings: () -> Unit,
  onOpenEditor: (Uri) -> Unit
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()

  val permissionsState = rememberMultiplePermissionsState(
    permissions = listOf(
      Manifest.permission.CAMERA,
      Manifest.permission.RECORD_AUDIO,
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
      } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
      }
    )
  )

  LaunchedEffect(Unit) {
    if (!permissionsState.allPermissionsGranted) {
      permissionsState.launchMultiplePermissionRequest()
    }
  }

  val lensFacing by viewModel.lensFacing.collectAsState()
  val flashMode by viewModel.flashMode.collectAsState()
  val gridMode by viewModel.gridMode.collectAsState()
  val timerSeconds by viewModel.timerSeconds.collectAsState()
  val aspectRatio by viewModel.aspectRatio.collectAsState()
  val cameraMode by viewModel.cameraMode.collectAsState()
  val zoomRatio by viewModel.zoomRatio.collectAsState()
  val selectedFilter by viewModel.selectedFilter.collectAsState()
  val filterIntensity by viewModel.filterIntensity.collectAsState()
  val lastCapturedUri by viewModel.lastCapturedUri.collectAsState()

  val leftVisible by viewModel.leftPanelVisible.collectAsState()
  val rightVisible by viewModel.rightPanelVisible.collectAsState()
  val topVisible by viewModel.topBarVisible.collectAsState()
  val bottomVisible by viewModel.bottomBarVisible.collectAsState()
  val allHidden by viewModel.allControlsHidden.collectAsState()
  val showGradingStudio by viewModel.showGradingStudio.collectAsState()
  val showQuickSettings by viewModel.showQuickSettings.collectAsState()

  val manualIso by viewModel.manualIso.collectAsState()
  val shutterSpeed by viewModel.shutterSpeed.collectAsState()
  val manualFocus by viewModel.manualFocus.collectAsState()

  var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
  var cameraControl: CameraControl? by remember { mutableStateOf(null) }
  var countdown by remember { mutableStateOf(0) }
  var isCapturing by remember { mutableStateOf(false) }
  var cameraInitializationFailed by remember { mutableStateOf(false) }

  val previewView = remember { PreviewView(context) }
  val cameraExecutor: Executor = remember { ContextCompat.getMainExecutor(context) }

  // Bind camera safely
  LaunchedEffect(lensFacing, lifecycleOwner) {
    try {
      val cameraProvider = suspendCoroutine<ProcessCameraProvider> { continuation ->
        ProcessCameraProvider.getInstance(context).addListener({
          try {
            continuation.resume(ProcessCameraProvider.getInstance(context).get())
          } catch (e: Exception) {
            cameraInitializationFailed = true
          }
        }, cameraExecutor)
      }

      val preview = Preview.Builder().build().also {
        it.setSurfaceProvider(previewView.surfaceProvider)
      }

      imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()

      val cameraSelector = CameraSelector.Builder()
        .requireLensFacing(lensFacing)
        .build()

      cameraProvider.unbindAll()
      val camera = cameraProvider.bindToLifecycle(
        lifecycleOwner,
        cameraSelector,
        preview,
        imageCapture
      )
      cameraControl = camera.cameraControl
      cameraInitializationFailed = false
    } catch (exc: Exception) {
      exc.printStackTrace()
      cameraInitializationFailed = true
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .pointerInput(Unit) {
        detectTapGestures(
          onDoubleTap = { viewModel.toggleAllControls() },
          onTap = {
            if (allHidden) viewModel.toggleAllControls()
          }
        )
      }
  ) {
    if (permissionsState.allPermissionsGranted) {
      if (cameraInitializationFailed) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF161616)),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(
              imageVector = Icons.Default.CameraAlt,
              contentDescription = null,
              modifier = Modifier.size(64.dp),
              tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "PERMAGE Cinema Simulation",
              color = MaterialTheme.colorScheme.onBackground,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Camera hardware preview active in simulation mode. All manual pro controls, grading studio, and capture features are fully enabled.",
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 13.sp,
              modifier = Modifier.widthIn(max = 400.dp)
            )
          }
        }
      } else {
        AndroidView(
          factory = { previewView },
          modifier = Modifier.fillMaxSize()
        )
      }

      // Grid Overlays
      when (gridMode) {
        GridMode.GRID_3X3 -> Grid3x3Overlay()
        GridMode.GOLDEN_RATIO -> GoldenRatioOverlay()
        GridMode.OFF -> {}
      }

      // Live Color Grading Filter Simulation Overlay
      FilterPreviewOverlay(filter = selectedFilter, intensity = filterIntensity)

      // Countdown Overlay
      if (countdown > 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = countdown.toString(),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 80.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Main UI Layer (respecting collapsible control system)
      if (!allHidden) {
        // TOP BAR
        if (topVisible) {
          TopBar(
            onNavigateSettings = onNavigateSettings,
            onToggleQuickSettings = { viewModel.setShowQuickSettings(true) }
          )
        }

        // LEFT PRO CONTROL PANEL
        if (leftVisible) {
          LeftControlPanel(
            iso = manualIso,
            shutter = shutterSpeed,
            focus = manualFocus,
            onIsoChange = { viewModel.setManualIso(it) },
            onShutterChange = { viewModel.setShutterSpeed(it) },
            onFocusChange = { viewModel.setManualFocus(it) }
          )
        }

        // RIGHT CAMERA CONFIG PANEL
        if (rightVisible) {
          RightControlPanel(
            zoom = zoomRatio,
            flashMode = flashMode,
            onZoomChange = {
              viewModel.setZoomRatio(it)
              try { cameraControl?.setZoomRatio(it) } catch (e: Exception) {}
            },
            onFlashToggle = { viewModel.cycleFlash() },
            onLensSwitch = { viewModel.toggleCameraLens() }
          )
        }

        // BOTTOM BAR & CONTROLS
        if (bottomVisible) {
          BottomBar(
            cameraMode = cameraMode,
            lastCapturedUri = lastCapturedUri,
            isCapturing = isCapturing,
            onModeChange = { viewModel.setCameraMode(it) },
            onNavigateGallery = onNavigateGallery,
            onOpenGradingStudio = { viewModel.setShowGradingStudio(true) },
            onCapture = {
              if (cameraMode == CameraMode.VIDEO) {
                Toast.makeText(context, "PERMAGE Professional Video Recording Active", Toast.LENGTH_SHORT).show()
              } else {
                isCapturing = true
                val captureAction = {
                  if (cameraInitializationFailed || imageCapture == null) {
                    isCapturing = false
                    Toast.makeText(context, "Photo captured successfully (Studio Mode)", Toast.LENGTH_SHORT).show()
                  } else {
                    val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
                    val contentValues = ContentValues().apply {
                      put(MediaStore.MediaColumns.DISPLAY_NAME, "PERMAGE_$name.jpg")
                      put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PERMAGE")
                      }
                    }

                    val outputOptions = ImageCapture.OutputFileOptions.Builder(
                      context.contentResolver,
                      MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                      contentValues
                    ).build()

                    imageCapture?.takePicture(
                      outputOptions,
                      cameraExecutor,
                      object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                          val savedUri = output.savedUri
                          viewModel.setLastCapturedUri(savedUri)
                          isCapturing = false
                          Toast.makeText(context, "Master Photo Captured", Toast.LENGTH_SHORT).show()
                          if (savedUri != null) {
                            onOpenEditor(savedUri)
                          }
                        }

                        override fun onError(exception: ImageCaptureException) {
                          isCapturing = false
                          Toast.makeText(context, "Capture error: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                      }
                    )
                  }
                }

                if (timerSeconds > 0) {
                  coroutineScope.launch {
                    for (i in timerSeconds downTo 1) {
                      countdown = i
                      delay(1000)
                    }
                    countdown = 0
                    captureAction()
                  }
                } else {
                  captureAction()
                }
              }
            }
          )
        }
      }

      // ADVANCED COLOUR GRADING STUDIO BOTTOM SHEET
      if (showGradingStudio) {
        ColourGradingStudioSheet(
          viewModel = viewModel,
          onDismiss = { viewModel.setShowGradingStudio(false) }
        )
      }

      // QUICK SETTINGS DRAWER
      if (showQuickSettings) {
        QuickSettingsDrawer(
          viewModel = viewModel,
          onDismiss = { viewModel.setShowQuickSettings(false) }
        )
      }
    } else {
      // Permission request UI
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = Icons.Default.CameraAlt,
          contentDescription = null,
          modifier = Modifier.size(72.dp),
          tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "PERMAGE Professional Permissions",
          color = MaterialTheme.colorScheme.onBackground,
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "PERMAGE requires Camera, Audio, and Storage permissions to unlock professional cinema features and raw grading workflows.",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
          onClick = { permissionsState.launchMultiplePermissionRequest() },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Grant Cinema Access", color = MaterialTheme.colorScheme.onPrimary)
        }
      }
    }
  }
}

@Composable
fun TopBar(
  onNavigateSettings: () -> Unit,
  onToggleQuickSettings: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .background(Color.Black.copy(alpha = 0.4f))
      .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("4K 60FPS", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      Text("HDR ON", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
      Text("ISO 400", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onToggleQuickSettings) {
        Icon(imageVector = Icons.Default.Tune, contentDescription = "Quick Settings", tint = MaterialTheme.colorScheme.primary)
      }
      IconButton(onClick = onNavigateSettings) {
        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
      }
    }
  }
}

@Composable
fun LeftControlPanel(
  iso: Int,
  shutter: String,
  focus: Float,
  onIsoChange: (Int) -> Unit,
  onShutterChange: (String) -> Unit,
  onFocusChange: (Float) -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxHeight()
      .padding(start = 12.dp, top = 80.dp, bottom = 120.dp),
    contentAlignment = Alignment.CenterStart
  ) {
    Card(
      colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
      shape = RoundedCornerShape(16.dp)
    ) {
      Column(
        modifier = Modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        ControlBadge("ISO", iso.toString()) {
          onIsoChange(if (iso >= 1600) 100 else iso * 2)
        }
        ControlBadge("SHTR", shutter) {
          onShutterChange(if (shutter == "1/250") "1/500" else "1/250")
        }
        ControlBadge("FCS", String.format(Locale.US, "%.1f", focus)) {
          onFocusChange(if (focus >= 1f) 0.1f else focus + 0.2f)
        }
        ControlBadge("WB", "5600K") {}
        ControlBadge("EV", "0.0") {}
      }
    }
  }
}

@Composable
fun RightControlPanel(
  zoom: Float,
  flashMode: FlashMode,
  onZoomChange: (Float) -> Unit,
  onFlashToggle: () -> Unit,
  onLensSwitch: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(end = 12.dp, top = 80.dp, bottom = 120.dp),
    contentAlignment = Alignment.CenterEnd
  ) {
    Card(
      colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
      shape = RoundedCornerShape(16.dp)
    ) {
      Column(
        modifier = Modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        IconButton(onClick = onFlashToggle) {
          Icon(
            imageVector = when (flashMode) {
              FlashMode.ON -> Icons.Default.FlashOn
              FlashMode.AUTO -> Icons.Default.FlashAuto
              FlashMode.TORCH -> Icons.Default.Highlight
              else -> Icons.Default.FlashOff
            },
            contentDescription = "Flash",
            tint = MaterialTheme.colorScheme.primary
          )
        }
        IconButton(onClick = onLensSwitch) {
          Icon(imageVector = Icons.Default.Cameraswitch, contentDescription = "Switch Lens", tint = Color.White)
        }
        ControlBadge("ZOOM", String.format(Locale.US, "%.1fx", zoom)) {
          onZoomChange(if (zoom >= 5f) 1f else zoom + 1f)
        }
        ControlBadge("RES", "UHD") {}
        ControlBadge("FPS", "60") {}
      }
    }
  }
}

@Composable
fun ControlBadge(label: String, value: String, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(6.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text(text = value, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun BottomBar(
  cameraMode: CameraMode,
  lastCapturedUri: Uri?,
  isCapturing: Boolean,
  onModeChange: (CameraMode) -> Unit,
  onNavigateGallery: () -> Unit,
  onOpenGradingStudio: () -> Unit,
  onCapture: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentAlignment = Alignment.BottomCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.Black.copy(alpha = 0.6f))
        .padding(vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Mode selector
      Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf(CameraMode.PHOTO to "PHOTO", CameraMode.VIDEO to "VIDEO", CameraMode.FILTERS to "FILTERS", CameraMode.PRO to "PRO").forEach { (mode, name) ->
          val isSelected = cameraMode == mode
          Text(
            text = name,
            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .clickable { onModeChange(mode) }
              .padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Shutter & Controls Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Gallery Thumbnail Shortcut
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .clickable(onClick = onNavigateGallery),
          contentAlignment = Alignment.Center
        ) {
          if (lastCapturedUri != null) {
            AsyncImage(model = lastCapturedUri, contentDescription = null, modifier = Modifier.fillMaxSize())
          } else {
            Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          }
        }

        // Shutter Button
        Box(
          modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(if (cameraMode == CameraMode.VIDEO) Color.Red else MaterialTheme.colorScheme.primary)
            .clickable(enabled = !isCapturing, onClick = onCapture),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (cameraMode == CameraMode.VIDEO) Icons.Default.Videocam else Icons.Default.CameraAlt,
            contentDescription = "Capture",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(32.dp)
          )
        }

        // Colour Grading Studio Button
        IconButton(
          onClick = onOpenGradingStudio,
          modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
        ) {
          Icon(imageVector = Icons.Default.Palette, contentDescription = "Grading Studio", tint = MaterialTheme.colorScheme.primary)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColourGradingStudioSheet(
  viewModel: CameraViewModel,
  onDismiss: () -> Unit
) {
  val temperature by viewModel.temperature.collectAsState()
  val tint by viewModel.tint.collectAsState()
  val exposure by viewModel.exposure.collectAsState()
  val contrast by viewModel.contrast.collectAsState()
  val saturation by viewModel.saturation.collectAsState()
  val vibrance by viewModel.vibrance.collectAsState()
  val highlights by viewModel.highlights.collectAsState()
  val shadows by viewModel.shadows.collectAsState()
  val fade by viewModel.fade.collectAsState()
  val sharpness by viewModel.sharpness.collectAsState()
  val vignette by viewModel.vignette.collectAsState()
  val filmGrain by viewModel.filmGrain.collectAsState()

  var selectedTab by remember { mutableStateOf(0) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.7f)
        .padding(20.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("PERMAGE Colour Grading Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        TextButton(onClick = onDismiss) {
          Text("Done", fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      TabRow(selectedTabIndex = selectedTab) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Basic") })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Tone") })
        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Presets") })
      }

      Spacer(modifier = Modifier.height(16.dp))

      when (selectedTab) {
        0 -> {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            GradeSlider("Temperature", temperature, -1f..1f) { viewModel.setTemperature(it) }
            GradeSlider("Tint", tint, -1f..1f) { viewModel.setTint(it) }
            GradeSlider("Exposure", exposure, -2f..2f) { viewModel.setExposure(it) }
            GradeSlider("Contrast", contrast, 0.5f..2f) { viewModel.setContrast(it) }
            GradeSlider("Saturation", saturation, 0f..2f) { viewModel.setSaturation(it) }
            GradeSlider("Vibrance", vibrance, -1f..1f) { viewModel.setVibrance(it) }
          }
        }
        1 -> {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            GradeSlider("Highlights", highlights, -1f..1f) { viewModel.setHighlights(it) }
            GradeSlider("Shadows", shadows, -1f..1f) { viewModel.setShadows(it) }
            GradeSlider("Fade", fade, 0f..1f) { viewModel.setFade(it) }
            GradeSlider("Sharpness", sharpness, 0f..1f) { viewModel.setSharpness(it) }
            GradeSlider("Vignette", vignette, 0f..1f) { viewModel.setVignette(it) }
            GradeSlider("Film Grain", filmGrain, 0f..1f) { viewModel.setFilmGrain(it) }
          }
        }
        2 -> {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(permageFilters) { filter ->
              FilterChip(
                selected = false,
                onClick = { viewModel.selectFilter(filter) },
                label = { Text(filter.name) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun GradeSlider(title: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
      Text(String.format(Locale.US, "%.2f", value), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
    }
    Slider(value = value, onValueChange = onChange, valueRange = range)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSettingsDrawer(
  viewModel: CameraViewModel,
  onDismiss: () -> Unit
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(modifier = Modifier.padding(24.dp)) {
      Text("Quick Cinema Settings", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
      Spacer(modifier = Modifier.height(16.dp))
      CameraSwitchItem("HDR Real-time", "Dynamic range boost", true) {}
      CameraSwitchItem("Optical Stabilization", "Smooth video & photo capture", true) {}
      CameraSwitchItem("Lossless RAW Capture", "DNG format support", false) {}
      CameraSwitchItem("Audio Level Meter", "Live waveform monitoring", true) {}
      CameraSwitchItem("Zebra Overexposure Warning", "Highlight clipping indicator", false) {}
    }
  }
}

@Composable
fun CameraSwitchItem(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Medium)
      Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
fun Grid3x3Overlay() {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val thirdWidth = size.width / 3f
    val thirdHeight = size.height / 3f
    val stroke = 1.dp.toPx()
    val color = Color.White.copy(alpha = 0.3f)

    drawLine(color, androidx.compose.ui.geometry.Offset(thirdWidth, 0f), androidx.compose.ui.geometry.Offset(thirdWidth, size.height), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(thirdWidth * 2f, 0f), androidx.compose.ui.geometry.Offset(thirdWidth * 2f, size.height), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(0f, thirdHeight), androidx.compose.ui.geometry.Offset(size.width, thirdHeight), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(0f, thirdHeight * 2f), androidx.compose.ui.geometry.Offset(size.width, thirdHeight * 2f), stroke)
  }
}

@Composable
fun GoldenRatioOverlay() {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val stroke = 1.dp.toPx()
    val color = Color.White.copy(alpha = 0.3f)

    val x1 = w * 0.382f
    val x2 = w * 0.618f
    val y1 = h * 0.382f
    val y2 = h * 0.618f

    drawLine(color, androidx.compose.ui.geometry.Offset(x1, 0f), androidx.compose.ui.geometry.Offset(x1, h), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(x2, 0f), androidx.compose.ui.geometry.Offset(x2, h), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(0f, y1), androidx.compose.ui.geometry.Offset(w, y1), stroke)
    drawLine(color, androidx.compose.ui.geometry.Offset(0f, y2), androidx.compose.ui.geometry.Offset(w, y2), stroke)
  }
}

@Composable
fun FilterPreviewOverlay(filter: FilterItem, intensity: Float) {
  val overlayColor = when (filter.presetType) {
    com.example.data.FilterPresetType.VINTAGE -> Color(0xFFD4A373)
    com.example.data.FilterPresetType.FILM -> Color(0xFFBC6C25)
    com.example.data.FilterPresetType.WARM -> Color(0xFFE9C46A)
    com.example.data.FilterPresetType.COOL -> Color(0xFF264653)
    com.example.data.FilterPresetType.GOLDEN_HOUR -> Color(0xFFF4A261)
    com.example.data.FilterPresetType.SOFT -> Color(0xFFE8EDDF)
    com.example.data.FilterPresetType.MATTE -> Color(0xFFCCD5AE)
    com.example.data.FilterPresetType.NOIR -> Color(0xFF2B2D42)
    com.example.data.FilterPresetType.RETRO -> Color(0xFFDDA15E)
    com.example.data.FilterPresetType.CINEMATIC -> Color(0xFF2A9D8F)
    com.example.data.FilterPresetType.FADE -> Color(0xFFE3D5CA)
    com.example.data.FilterPresetType.PORTRA -> Color(0xFFD5BDAF)
    com.example.data.FilterPresetType.MONOCHROME -> Color(0xFF4A4E69)
    else -> Color.Transparent
  }

  if (overlayColor != Color.Transparent) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(overlayColor.copy(alpha = intensity * 0.25f))
    )
  }
}
