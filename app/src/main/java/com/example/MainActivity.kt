package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.camera.CameraScreen
import com.example.ui.camera.CameraViewModel
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.gallery.GalleryScreen
import com.example.ui.gallery.GalleryViewModel
import com.example.ui.gallery.MediaViewerScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.PermageTheme
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PermageTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          val navController = rememberNavController()
          val cameraViewModel: CameraViewModel = viewModel()
          val galleryViewModel: GalleryViewModel = viewModel()
          val editorViewModel: EditorViewModel = viewModel()

          NavHost(navController = navController, startDestination = "camera") {
            composable("camera") {
              CameraScreen(
                viewModel = cameraViewModel,
                onNavigateGallery = { navController.navigate("gallery") },
                onNavigateSettings = { navController.navigate("settings") },
                onOpenEditor = { uri ->
                  val encoded = URLEncoder.encode(uri.toString(), StandardCharsets.UTF_8.toString())
                  navController.navigate("editor/$encoded")
                }
              )
            }
            composable("gallery") {
              GalleryScreen(
                viewModel = galleryViewModel,
                onBack = { navController.popBackStack() },
                onOpenViewer = { mediaItem ->
                  val encoded = URLEncoder.encode(mediaItem.uri.toString(), StandardCharsets.UTF_8.toString())
                  navController.navigate("viewer/$encoded/${mediaItem.name}/${mediaItem.type.name}/${mediaItem.dateAdded}/${mediaItem.size}")
                }
              )
            }
            composable("settings") {
              SettingsScreen(
                onBack = { navController.popBackStack() }
              )
            }
            composable("editor/{uri}") { backStackEntry ->
              val encodedUri = backStackEntry.arguments?.getString("uri") ?: ""
              val decodedUri = Uri.parse(URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.toString()))
              EditorScreen(
                imageUri = decodedUri,
                viewModel = editorViewModel,
                onBack = { navController.popBackStack() }
              )
            }
            composable("viewer/{uri}/{name}/{type}/{date}/{size}") { backStackEntry ->
              val encodedUri = backStackEntry.arguments?.getString("uri") ?: ""
              val decodedUri = Uri.parse(URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.toString()))
              val name = backStackEntry.arguments?.getString("name") ?: "Media"
              val typeStr = backStackEntry.arguments?.getString("type") ?: "PHOTO"
              val date = backStackEntry.arguments?.getString("date")?.toLongOrNull() ?: System.currentTimeMillis()
              val size = backStackEntry.arguments?.getString("size")?.toLongOrNull() ?: 0L

              val mediaItem = com.example.data.MediaItem(
                id = 0L,
                uri = decodedUri,
                name = name,
                dateAdded = date,
                size = size,
                type = try { com.example.data.MediaType.valueOf(typeStr) } catch (e: Exception) { com.example.data.MediaType.PHOTO }
              )

              MediaViewerScreen(
                mediaItem = mediaItem,
                viewModel = galleryViewModel,
                onBack = { navController.popBackStack() },
                onOpenEditor = { uri ->
                  val encoded = URLEncoder.encode(uri.toString(), StandardCharsets.UTF_8.toString())
                  navController.navigate("editor/$encoded")
                }
              )
            }
          }
        }
      }
    }
  }
}
