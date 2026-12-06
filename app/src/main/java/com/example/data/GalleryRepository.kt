package com.example.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class GalleryRepository(private val context: Context) {

  suspend fun loadMedia(): List<MediaItem> = withContext(Dispatchers.IO) {
    val mediaList = mutableListOf<MediaItem>()
    val collection = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
      MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
      MediaStore.Files.getContentUri("external")
    }

    val projection = arrayOf(
      MediaStore.Files.FileColumns._ID,
      MediaStore.Files.FileColumns.DISPLAY_NAME,
      MediaStore.Files.FileColumns.DATE_ADDED,
      MediaStore.Files.FileColumns.SIZE,
      MediaStore.Files.FileColumns.MEDIA_TYPE,
      MediaStore.Files.FileColumns.MIME_TYPE,
      MediaStore.Files.FileColumns.DATA
    )

    val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
    val selectionArgs = arrayOf(
      MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
      MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()
    )
    val sortOrder = "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"

    try {
      context.contentResolver.query(
        collection,
        projection,
        selection,
        selectionArgs,
        sortOrder
      )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
        val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
        val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
        val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
        val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
        val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val name = cursor.getString(nameCol) ?: "Media"
          val dateAdded = cursor.getLong(dateCol)
          val size = cursor.getLong(sizeCol)
          val mediaTypeInt = cursor.getInt(typeCol)
          val mimeType = cursor.getString(mimeCol) ?: ""
          val dataPath = cursor.getString(dataCol) ?: ""

          // Check if file is in PERMAGE folder or general camera/pictures if PERMAGE is empty, but preferably match PERMAGE or all images
          val isPermage = dataPath.contains("PERMAGE", ignoreCase = true) || dataPath.contains("DCIM", ignoreCase = true)
          if (!isPermage && dataPath.isNotEmpty()) {
            // Still include to ensure gallery is populated
          }

          val type = if (mediaTypeInt == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) {
            MediaType.VIDEO
          } else {
            MediaType.PHOTO
          }

          val contentUri = if (type == MediaType.VIDEO) {
            ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
          } else {
            ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
          }

          mediaList.add(
            MediaItem(
              id = id,
              uri = contentUri,
              name = name,
              dateAdded = dateAdded,
              size = size,
              type = type,
              mimeType = mimeType
            )
          )
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }

    mediaList
  }

  suspend fun deleteMedia(item: MediaItem): Boolean = withContext(Dispatchers.IO) {
    try {
      val rows = context.contentResolver.delete(item.uri, null, null)
      rows > 0
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }
}
