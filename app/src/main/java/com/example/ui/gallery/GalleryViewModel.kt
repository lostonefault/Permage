package com.example.ui.gallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GalleryRepository
import com.example.data.MediaItem
import com.example.data.MediaType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = GalleryRepository(application)

  private val _mediaList = MutableStateFlow<List<MediaItem>>(emptyList())
  val mediaList: StateFlow<List<MediaItem>> = _mediaList.asStateFlow()

  private val _selectedTab = MutableStateFlow(MediaType.PHOTO)
  val selectedTab: StateFlow<MediaType> = _selectedTab.asStateFlow()

  private val _selectedMedia = MutableStateFlow<MediaItem?>(null)
  val selectedMedia: StateFlow<MediaItem?> = _selectedMedia.asStateFlow()

  init {
    loadMedia()
  }

  fun loadMedia() {
    viewModelScope.launch {
      _mediaList.value = repository.loadMedia()
    }
  }

  fun setSelectedTab(type: MediaType) {
    _selectedTab.value = type
  }

  fun setSelectedMedia(item: MediaItem?) {
    _selectedMedia.value = item
  }

  fun deleteMedia(item: MediaItem, onComplete: (Boolean) -> Unit) {
    viewModelScope.launch {
      val success = repository.deleteMedia(item)
      if (success) {
        loadMedia()
        if (_selectedMedia.value == item) {
          _selectedMedia.value = null
        }
      }
      onComplete(success)
    }
  }
}
