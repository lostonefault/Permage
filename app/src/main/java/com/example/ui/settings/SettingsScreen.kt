package com.example.ui.settings

import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  onBack: () -> Unit
) {
  var saveLocationGeo by remember { mutableStateOf(true) }
  var shutterSound by remember { mutableStateOf(true) }
  var mirrorSelfie by remember { mutableStateOf(true) }
  var hdrEnabled by remember { mutableStateOf(true) }
  var videoStabilization by remember { mutableStateOf(true) }
  var darkMode by remember { mutableStateOf(true) }

  // Storage info calculation
  val stat = StatFs(Environment.getExternalStorageDirectory().path)
  val totalGb = String.format(Locale.US, "%.1f GB", stat.totalBytes / (1024.0 * 1024.0 * 1024.0))
  val freeGb = String.format(Locale.US, "%.1f GB available", stat.availableBytes / (1024.0 * 1024.0 * 1024.0))

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("PERMAGE Settings", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        SettingsSectionHeader("Photo Settings")
        SettingsSwitchItem("HDR Capture", "Automatically balance highlights and shadows", hdrEnabled) { hdrEnabled = it }
        SettingsDropdownItem("Photo Resolution", "Maximum Supported (48MP / 12MP)")
        SettingsDropdownItem("JPEG Quality", "High (95%)")
      }

      item {
        SettingsSectionHeader("Video Settings")
        SettingsDropdownItem("Video Resolution", "1080p Full HD (60 FPS)")
        SettingsSwitchItem("Video Stabilization", "Smooth out handheld jitter", videoStabilization) { videoStabilization = it }
        SettingsDropdownItem("Video Format", "H.264 / MP4")
      }

      item {
        SettingsSectionHeader("Camera Controls")
        SettingsSwitchItem("Save Location Info", "Embed GPS coordinates into metadata", saveLocationGeo) { saveLocationGeo = it }
        SettingsSwitchItem("Shutter Sound", "Play mechanical shutter feedback", shutterSound) { shutterSound = it }
        SettingsSwitchItem("Mirror Front Camera", "Save selfies as previewed", mirrorSelfie) { mirrorSelfie = it }
      }

      item {
        SettingsSectionHeader("Appearance & Storage")
        SettingsSwitchItem("Dark Mode Theme", "Immersive charcoal aesthetic", darkMode) { darkMode = it }
        SettingsInfoItem("Device Storage", "$freeGb free of $totalGb")
      }

      item {
        SettingsSectionHeader("About PERMAGE")
        SettingsInfoItem("App Version", "1.0.0 Professional")
        SettingsInfoItem("Device Model", "${Build.MANUFACTURER} ${Build.MODEL}")
        SettingsInfoItem("Android Version", "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        SettingsInfoItem("Camera API", "CameraX 1.5.0 with Camera2 Interop")
      }
    }
  }
}

@Composable
fun SettingsSectionHeader(title: String) {
  Text(
    text = title,
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    modifier = Modifier.padding(vertical = 8.dp)
  )
}

@Composable
fun SettingsSwitchItem(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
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
fun SettingsDropdownItem(title: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(text = title, color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    Text(text = value, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
  }
}

@Composable
fun SettingsInfoItem(title: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(text = title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
    Text(text = value, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium)
  }
}
