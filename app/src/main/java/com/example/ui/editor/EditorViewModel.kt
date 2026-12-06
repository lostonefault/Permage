package com.example.ui.editor

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EditorViewModel(application: Application) : AndroidViewModel(application) {
  private val _brightness = MutableStateFlow(0f) // -1f to 1f
  val brightness: StateFlow<Float> = _brightness.asStateFlow()

  private val _contrast = MutableStateFlow(1f) // 0.5f to 2f
  val contrast: StateFlow<Float> = _contrast.asStateFlow()

  private val _saturation = MutableStateFlow(1f) // 0f to 2f
  val saturation: StateFlow<Float> = _saturation.asStateFlow()

  private val _vignette = MutableStateFlow(0f) // 0f to 1f
  val vignette: StateFlow<Float> = _vignette.asStateFlow()

  private val _sharpness = MutableStateFlow(0f) // 0f to 1f
  val sharpness: StateFlow<Float> = _sharpness.asStateFlow()

  private val _rotation = MutableStateFlow(0) // 0, 90, 180, 270
  val rotation: StateFlow<Int> = _rotation.asStateFlow()

  private val _showBefore = MutableStateFlow(false)
  val showBefore: StateFlow<Boolean> = _showBefore.asStateFlow()

  fun setBrightness(value: Float) { _brightness.value = value }
  fun setContrast(value: Float) { _contrast.value = value }
  fun setSaturation(value: Float) { _saturation.value = value }
  fun setVignette(value: Float) { _vignette.value = value }
  fun setSharpness(value: Float) { _sharpness.value = value }
  fun rotateClockwise() { _rotation.value = (_rotation.value + 90) % 360 }
  fun setShowBefore(show: Boolean) { _showBefore.value = show }

  fun resetAdjustments() {
    _brightness.value = 0f
    _contrast.value = 1f
    _saturation.value = 1f
    _vignette.value = 0f
    _sharpness.value = 0f
    _rotation.value = 0
  }
}
