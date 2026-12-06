package com.example.ui.gallery

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.data.MediaType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaViewerScreen(
  mediaItem: MediaItem,
  viewModel: GalleryViewModel,
  onBack: () -> Unit,
  onOpenEditor: (android.net.Uri) -> Unit
) {
  val context = LocalContext.current
  var showInfo by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(mediaItem.name, fontSize = 16.sp) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { showInfo = !showInfo }) {
            Icon(imageVector = Icons.Default.Info, contentDescription = "Info")
          }
          IconButton(onClick = {
            val intent = Intent(Intent.ACTION_SEND).apply {
              type = if (mediaItem.type == MediaType.VIDEO) "video/*" else "image/*"
              putExtra(Intent.EXTRA_STREAM, mediaItem.uri)
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share via PERMAGE"))
          }) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
          }
          if (mediaItem.type == MediaType.PHOTO) {
            IconButton(onClick = { onOpenEditor(mediaItem.uri) }) {
              Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
            }
          }
          IconButton(onClick = {
            viewModel.deleteMedia(mediaItem) { success ->
              if (success) {
                Toast.makeText(context, "Media deleted", Toast.LENGTH_SHORT).show()
                onBack()
              } else {
                Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show()
              }
            }
          }) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Black.copy(alpha = 0.7f),
          titleContentColor = Color.White,
          actionIconContentColor = Color.White
        )
      )
    },
    containerColor = Color.Black
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentAlignment = Alignment.Center
    ) {
      AsyncImage(
        model = mediaItem.uri,
        contentDescription = mediaItem.name,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
      )

      if (showInfo) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val dateStr = dateFormat.format(Date(mediaItem.dateAdded * 1000L))
        val sizeMb = String.format(Locale.US, "%.2f MB", mediaItem.size / (1024.0 * 1024.0))

        Card(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp)
            .fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text("File Information", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Name: ${mediaItem.name}", fontSize = 14.sp)
            Text("Type: ${mediaItem.type.name}", fontSize = 14.sp)
            Text("Size: $sizeMb", fontSize = 14.sp)
            Text("Captured: $dateStr", fontSize = 14.sp)
            Text("MimeType: ${mediaItem.mimeType}", fontSize = 14.sp)
          }
        }
      }
    }
  }
}
