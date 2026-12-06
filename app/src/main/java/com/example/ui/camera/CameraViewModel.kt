package com.example.ui.camera

import android.app.Application
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.lifecycle.AndroidViewModel
import com.example.data.FilterItem
import com.example.data.permageFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class FlashMode { AUTO, ON, OFF, TORCH }
enum class GridMode { OFF, GRID_3X3, GOLDEN_RATIO }
enum class CameraMode { PHOTO, VIDEO, FILTERS, PRO }
enum class AspectRatioMode { RATIO_4_3, RATIO_16_9, RATIO_FULL }

class CameraViewModel(application: Application) : AndroidViewModel(application) {

  private val _lensFacing = MutableStateFlow(CameraSelector.LENS_FACING_BACK)
  val lensFacing: StateFlow<Int> = _lensFacing.asStateFlow()

  private val _flashMode = MutableStateFlow(FlashMode.OFF)
  val flashMode: StateFlow<FlashMode> = _flashMode.asStateFlow()

  private val _gridMode = MutableStateFlow(GridMode.OFF)
  val gridMode: StateFlow<GridMode> = _gridMode.asStateFlow()

  private val _timerSeconds = MutableStateFlow(0)
  val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

  private val _aspectRatio = MutableStateFlow(AspectRatioMode.RATIO_4_3)
  val aspectRatio: StateFlow<AspectRatioMode> = _aspectRatio.asStateFlow()

  private val _cameraMode = MutableStateFlow(CameraMode.PHOTO)
  val cameraMode: StateFlow<CameraMode> = _cameraMode.asStateFlow()

  private val _zoomRatio = MutableStateFlow(1.0f)
  val zoomRatio: StateFlow<Float> = _zoomRatio.asStateFlow()

  private val _selectedFilter = MutableStateFlow(permageFilters.first())
  val selectedFilter: StateFlow<FilterItem> = _selectedFilter.asStateFlow()

  private val _filterIntensity = MutableStateFlow(0.8f)
  val filterIntensity: StateFlow<Float> = _filterIntensity.asStateFlow()

  private val _isRecording = MutableStateFlow(false)
  val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

  private val _lastCapturedUri = MutableStateFlow<Uri?>(null)
  val lastCapturedUri: StateFlow<Uri?> = _lastCapturedUri.asStateFlow()

  // Collapsible controls system
  private val _leftPanelVisible = MutableStateFlow(true)
  val leftPanelVisible: StateFlow<Boolean> = _leftPanelVisible.asStateFlow()

  private val _rightPanelVisible = MutableStateFlow(true)
  val rightPanelVisible: StateFlow<Boolean> = _rightPanelVisible.asStateFlow()

  private val _topBarVisible = MutableStateFlow(true)
  val topBarVisible: StateFlow<Boolean> = _topBarVisible.asStateFlow()

  private val _bottomBarVisible = MutableStateFlow(true)
  val bottomBarVisible: StateFlow<Boolean> = _bottomBarVisible.asStateFlow()

  private val _allControlsHidden = MutableStateFlow(false)
  val allControlsHidden: StateFlow<Boolean> = _allControlsHidden.asStateFlow()

  // Advanced Colour Grading Studio state
  private val _showGradingStudio = MutableStateFlow(false)
  val showGradingStudio: StateFlow<Boolean> = _showGradingStudio.asStateFlow()

  private val _showQuickSettings = MutableStateFlow(false)
  val showQuickSettings: StateFlow<Boolean> = _showQuickSettings.asStateFlow()

  // Colour adjustments
  private val _temperature = MutableStateFlow(0f) // -1f to 1f
  val temperature: StateFlow<Float> = _temperature.asStateFlow()

  private val _tint = MutableStateFlow(0f)
  val tint: StateFlow<Float> = _tint.asStateFlow()

  private val _exposure = MutableStateFlow(0f)
  val exposure: StateFlow<Float> = _exposure.asStateFlow()

  private val _contrast = MutableStateFlow(1f)
  val contrast: StateFlow<Float> = _contrast.asStateFlow()

  private val _saturation = MutableStateFlow(1f)
  val saturation: StateFlow<Float> = _saturation.asStateFlow()

  private val _vibrance = MutableStateFlow(0f)
  val vibrance: StateFlow<Float> = _vibrance.asStateFlow()

  private val _highlights = MutableStateFlow(0f)
  val highlights: StateFlow<Float> = _highlights.asStateFlow()

  private val _shadows = MutableStateFlow(0f)
  val shadows: StateFlow<Float> = _shadows.asStateFlow()

  private val _fade = MutableStateFlow(0f)
  val fade: StateFlow<Float> = _fade.asStateFlow()

  private val _sharpness = MutableStateFlow(0f)
  val sharpness: StateFlow<Float> = _sharpness.asStateFlow()

  private val _vignette = MutableStateFlow(0f)
  val vignette: StateFlow<Float> = _vignette.asStateFlow()

  private val _filmGrain = MutableStateFlow(0f)
  val filmGrain: StateFlow<Float> = _filmGrain.asStateFlow()

  // Manual camera controls
  private val _manualIso = MutableStateFlow(400)
  val manualIso: StateFlow<Int> = _manualIso.asStateFlow()

  private val _shutterSpeed = MutableStateFlow("1/250")
  val shutterSpeed: StateFlow<String> = _shutterSpeed.asStateFlow()

  private val _manualFocus = MutableStateFlow(0.5f)
  val manualFocus: StateFlow<Float> = _manualFocus.asStateFlow()

  fun toggleCameraLens() {
    _lensFacing.value = if (_lensFacing.value == CameraSelector.LENS_FACING_BACK) {
      CameraSelector.LENS_FACING_FRONT
    } else {
      CameraSelector.LENS_FACING_BACK
    }
  }

  fun setFlashMode(mode: FlashMode) { _flashMode.value = mode }
  fun cycleFlash() {
    _flashMode.value = when (_flashMode.value) {
      FlashMode.OFF -> FlashMode.AUTO
      FlashMode.AUTO -> FlashMode.ON
      FlashMode.ON -> FlashMode.TORCH
      FlashMode.TORCH -> FlashMode.OFF
    }
  }

  fun cycleGrid() {
    _gridMode.value = when (_gridMode.value) {
      GridMode.OFF -> GridMode.GRID_3X3
      GridMode.GRID_3X3 -> GridMode.GOLDEN_RATIO
      GridMode.GOLDEN_RATIO -> GridMode.OFF
    }
  }

  fun cycleTimer() {
    _timerSeconds.value = when (_timerSeconds.value) {
      0 -> 3
      3 -> 5
      5 -> 10
      else -> 0
    }
  }

  fun setAspectRatio(ratio: AspectRatioMode) { _aspectRatio.value = ratio }
  fun setCameraMode(mode: CameraMode) { _cameraMode.value = mode }
  fun setZoomRatio(zoom: Float) { _zoomRatio.value = zoom.coerceIn(1.0f, 10.0f) }

  fun selectFilter(filter: FilterItem) { _selectedFilter.value = filter }
  fun setFilterIntensity(intensity: Float) { _filterIntensity.value = intensity.coerceIn(0f, 1f) }

  fun setRecording(recording: Boolean) { _isRecording.value = recording }
  fun setLastCapturedUri(uri: Uri?) { _lastCapturedUri.value = uri }

  // Collapsible controls
  fun toggleAllControls() {
    _allControlsHidden.value = !_allControlsHidden.value
  }

  fun toggleLeftPanel() { _leftPanelVisible.value = !_leftPanelVisible.value }
  fun toggleRightPanel() { _rightPanelVisible.value = !_rightPanelVisible.value }
  fun toggleTopBar() { _topBarVisible.value = !_topBarVisible.value }
  fun toggleBottomBar() { _bottomBarVisible.value = !_bottomBarVisible.value }

  // Grading Studio & Quick Settings
  fun setShowGradingStudio(show: Boolean) { _showGradingStudio.value = show }
  fun setShowQuickSettings(show: Boolean) { _showQuickSettings.value = show }

  // Grading setters
  fun setTemperature(v: Float) { _temperature.value = v }
  fun setTint(v: Float) { _tint.value = v }
  fun setExposure(v: Float) { _exposure.value = v }
  fun setContrast(v: Float) { _contrast.value = v }
  fun setSaturation(v: Float) { _saturation.value = v }
  fun setVibrance(v: Float) { _vibrance.value = v }
  fun setHighlights(v: Float) { _highlights.value = v }
  fun setShadows(v: Float) { _shadows.value = v }
  fun setFade(v: Float) { _fade.value = v }
  fun setSharpness(v: Float) { _sharpness.value = v }
  fun setVignette(v: Float) { _vignette.value = v }
  fun setFilmGrain(v: Float) { _filmGrain.value = v }

  // Manual controls setters
  fun setManualIso(iso: Int) { _manualIso.value = iso }
  fun setShutterSpeed(speed: String) { _shutterSpeed.value = speed }
  fun setManualFocus(focus: Float) { _manualFocus.value = focus }
}
