package com.example.data

import android.net.Uri

enum class MediaType {
  PHOTO,
  VIDEO
}

data class MediaItem(
  val id: Long,
  val uri: Uri,
  val name: String,
  val dateAdded: Long,
  val size: Long,
  val type: MediaType,
  val duration: Long = 0L, // For videos in ms
  val width: Int = 0,
  val height: Int = 0,
  val isFavorite: Boolean = false,
  val mimeType: String = ""
)
