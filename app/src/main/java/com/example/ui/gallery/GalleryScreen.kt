package com.example.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.data.MediaType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
  viewModel: GalleryViewModel,
  onBack: () -> Unit,
  onOpenViewer: (MediaItem) -> Unit
) {
  val mediaList by viewModel.mediaList.collectAsState()
  val selectedTab by viewModel.selectedTab.collectAsState()

  val filteredMedia = mediaList.filter { it.type == selectedTab }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("PERMAGE Gallery", fontWeight = FontWeight.Bold) },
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Tab selector: Photos / Videos
      TabRow(
        selectedTabIndex = if (selectedTab == MediaType.PHOTO) 0 else 1,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
      ) {
        Tab(
          selected = selectedTab == MediaType.PHOTO,
          onClick = { viewModel.setSelectedTab(MediaType.PHOTO) },
          text = { Text("Photos (${mediaList.count { it.type == MediaType.PHOTO }})") }
        )
        Tab(
          selected = selectedTab == MediaType.VIDEO,
          onClick = { viewModel.setSelectedTab(MediaType.VIDEO) },
          text = { Text("Videos (${mediaList.count { it.type == MediaType.VIDEO }})") }
        )
      }

      if (filteredMedia.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .weight(1f),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = if (selectedTab == MediaType.PHOTO) Icons.Default.Photo else Icons.Default.Videocam,
              contentDescription = null,
              modifier = Modifier.size(64.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No ${selectedTab.name.lowercase()}s captured yet",
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 16.sp
            )
          }
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Fixed(3),
          modifier = Modifier
            .fillMaxSize()
            .weight(1f),
          contentPadding = PaddingValues(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          items(filteredMedia) { item ->
            Box(
              modifier = Modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onOpenViewer(item) }
            ) {
              AsyncImage(
                model = item.uri,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
              if (item.type == MediaType.VIDEO) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Video",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
