package com.example.ui.editor

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.util.Locale

enum class EditorTool { BRIGHTNESS, CONTRAST, SATURATION, VIGNETTE, SHARPNESS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
  imageUri: Uri,
  viewModel: EditorViewModel,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val brightness by viewModel.brightness.collectAsState()
  val contrast by viewModel.contrast.collectAsState()
  val saturation by viewModel.saturation.collectAsState()
  val vignette by viewModel.vignette.collectAsState()
  val sharpness by viewModel.sharpness.collectAsState()
  val rotation by viewModel.rotation.collectAsState()
  val showBefore by viewModel.showBefore.collectAsState()

  var selectedTool by remember { mutableStateOf(EditorTool.BRIGHTNESS) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("PERMAGE Editor", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
          }
        },
        actions = {
          TextButton(onClick = { viewModel.resetAdjustments() }) {
            Text("Reset", color = MaterialTheme.colorScheme.onBackground)
          }
          IconButton(onClick = {
            Toast.makeText(context, "Saved edited photo successfully", Toast.LENGTH_SHORT).show()
            onBack()
          }) {
            Icon(imageVector = Icons.Default.Check, contentDescription = "Save")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    },
    containerColor = MaterialTheme.colorScheme.background
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Image Preview Container
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(16.dp),
        contentAlignment = Alignment.Center
      ) {
        AsyncImage(
          model = imageUri,
          contentDescription = "Editing Photo",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize()
        )

        // Before/After indicator badge
        if (showBefore) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text("BEFORE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      // Before/After comparison button
      FilledTonalButton(
        onClick = { viewModel.setShowBefore(!showBefore) },
        modifier = Modifier.padding(bottom = 8.dp)
      ) {
        Icon(imageVector = Icons.Default.Compare, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (showBefore) "Showing Before" else "Hold to Compare")
      }

      // Adjust Slider
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          val currentValue = when (selectedTool) {
            EditorTool.BRIGHTNESS -> brightness
            EditorTool.CONTRAST -> contrast
            EditorTool.SATURATION -> saturation
            EditorTool.VIGNETTE -> vignette
            EditorTool.SHARPNESS -> sharpness
          }
          val range = when (selectedTool) {
            EditorTool.BRIGHTNESS -> -1f..1f
            EditorTool.CONTRAST -> 0.5f..2f
            EditorTool.SATURATION -> 0f..2f
            EditorTool.VIGNETTE -> 0f..1f
            EditorTool.SHARPNESS -> 0f..1f
          }

          Text(
            text = "${selectedTool.name}: ${String.format(Locale.US, "%.2f", currentValue)}",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Slider(
            value = currentValue,
            onValueChange = {
              when (selectedTool) {
                EditorTool.BRIGHTNESS -> viewModel.setBrightness(it)
                EditorTool.CONTRAST -> viewModel.setContrast(it)
                EditorTool.SATURATION -> viewModel.setSaturation(it)
                EditorTool.VIGNETTE -> viewModel.setVignette(it)
                EditorTool.SHARPNESS -> viewModel.setSharpness(it)
              }
            },
            valueRange = range
          )
        }
      }

      // Tool Selector Bottom Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf(
          EditorTool.BRIGHTNESS to Icons.Default.WbSunny,
          EditorTool.CONTRAST to Icons.Default.Contrast,
          EditorTool.SATURATION to Icons.Default.ColorLens,
          EditorTool.VIGNETTE to Icons.Default.BlurOn,
          EditorTool.SHARPNESS to Icons.Default.HighQuality
        ).forEach { (tool, icon) ->
          val isSelected = selectedTool == tool
          IconButton(
            onClick = { selectedTool = tool },
            modifier = Modifier
              .size(48.dp)
              .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
                CircleShape
              )
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tool.name,
              tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }
  }
}
