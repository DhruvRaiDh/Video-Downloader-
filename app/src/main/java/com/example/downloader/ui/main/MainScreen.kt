package com.example.downloader.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.downloader.theme.*
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.downloader.data.DownloadManager
import com.example.downloader.data.DownloadJobState
import java.io.File

@Composable
fun MainScreen(
  sharedUrl: String? = null,
  onItemClick: ((androidx.navigation3.runtime.NavKey) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var selectedTabIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }

  Scaffold(
    containerColor = DarkBackground,
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        modifier = Modifier
          .border(1.dp, GlassBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
      ) {
        NavigationBarItem(
          selected = selectedTabIndex == 0,
          onClick = { selectedTabIndex = 0 },
          icon = {
            Icon(
              if (selectedTabIndex == 0) Icons.Filled.Download else Icons.Outlined.Download,
              contentDescription = "Download"
            )
          },
          label = { Text("Download", fontSize = 11.sp, letterSpacing = 0.5.sp) },
          colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = DarkOnSurfaceVariant,
            unselectedTextColor = DarkOnSurfaceVariant
          )
        )
        NavigationBarItem(
          selected = selectedTabIndex == 1,
          onClick = { selectedTabIndex = 1 },
          icon = {
            Icon(
              if (selectedTabIndex == 1) Icons.Filled.Folder else Icons.Outlined.Folder,
              contentDescription = "Files"
            )
          },
          label = { Text("Files", fontSize = 11.sp, letterSpacing = 0.5.sp) },
          colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = DarkOnSurfaceVariant,
            unselectedTextColor = DarkOnSurfaceVariant
          )
        )
        NavigationBarItem(
          selected = selectedTabIndex == 2,
          onClick = { selectedTabIndex = 2 },
          icon = {
            Icon(
              if (selectedTabIndex == 2) Icons.Filled.Settings else Icons.Outlined.Settings,
              contentDescription = "Settings"
            )
          },
          label = { Text("Settings", fontSize = 11.sp, letterSpacing = 0.5.sp) },
          colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = DarkOnSurfaceVariant,
            unselectedTextColor = DarkOnSurfaceVariant
          )
        )
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(DarkBackground)
    ) {
      when (selectedTabIndex) {
        0 -> DownloaderTab(sharedUrl = sharedUrl)
        1 -> FileManagerTab(onItemClick = onItemClick)
        2 -> SettingsTab()
      }
    }
  }
}

// ═══════════════════════════════════════════════════════
// Downloader Tab — 2-step: Fetch Info → Download
// ═══════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloaderTab(
    sharedUrl: String? = null,
    viewModel: DownloaderViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
  var urlText by remember { mutableStateOf(sharedUrl ?: "") }
  var selectedFormat by remember { mutableStateOf<FormatOption?>(null) }
  var isPlaylist by remember { mutableStateOf(false) }
  val selectedPlaylistItems = remember { androidx.compose.runtime.mutableStateListOf<String>() }
  var playlistLimit by remember { mutableStateOf(10) }

  val state by viewModel.state.collectAsState()
  val activeJobs by DownloadManager.jobs.collectAsState()

  // Automatically fetch if a URL was shared
  LaunchedEffect(sharedUrl) {
      if (!sharedUrl.isNullOrBlank() && state is DownloadState.Idle) {
          viewModel.fetchInfo(sharedUrl)
      }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    item {
      Spacer(modifier = Modifier.height(40.dp))

      // App Icon
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(72.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), Color.Transparent)
            )
          )
      ) {
        Icon(
          Icons.Default.CloudDownload, contentDescription = null,
          modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text("NeonLoad", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = DarkOnSurface, letterSpacing = (-0.5).sp)
      Text("Paste a URL to get started", fontSize = 13.sp, color = DarkOnSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
    }

    // ── URL Input Card ──
    item {
      Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text("MEDIA URL", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 8.dp))

          OutlinedTextField(
            value = urlText,
            onValueChange = { urlText = it },
            placeholder = { Text("https://youtube.com/watch?v=...", color = DarkOutline) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = state is DownloadState.Idle || state is DownloadState.Error || state is DownloadState.Success,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = DarkOutlineVariant,
              cursorColor = MaterialTheme.colorScheme.primary,
              focusedTextColor = DarkOnSurface,
              unfocusedTextColor = DarkOnSurface,
            ),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Link, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
          )
          
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
              Checkbox(
                  checked = isPlaylist, 
                  onCheckedChange = { isPlaylist = it }, 
                  colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary, uncheckedColor = DarkOutlineVariant)
              )
              Text("Download as Playlist", fontSize = 13.sp, color = DarkOnSurfaceVariant)
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Fetch Info button (Step 1)
          if (state is DownloadState.Idle || state is DownloadState.Error || state is DownloadState.Success) {
            Button(
              onClick = {
                selectedFormat = null
                selectedPlaylistItems.clear()
                playlistLimit = 10
                viewModel.fetchInfo(urlText, isPlaylist)
              },
              modifier = Modifier.fillMaxWidth().height(48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = Color.White
              )
            ) {
              Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Fetch Video Info", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }

    // ── Fetching Spinner ──
    if (state is DownloadState.FetchingInfo) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Text("Fetching video info...", color = DarkOnSurface, fontSize = 14.sp)
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // ── Video Info + Quality Selection (Step 2) ──
    if (state is DownloadState.InfoReady) {
      val info = (state as DownloadState.InfoReady).info

      item {
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {

            // Title
            Text(
              text = info.title,
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
              color = DarkOnSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )

            // Duration
            if (info.duration != null) {
              Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = DarkOnSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(info.duration, fontSize = 12.sp, color = DarkOnSurfaceVariant)
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quality label
            Text("SELECT QUALITY", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Quality chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(info.formats) { format ->
                val isSelected = selectedFormat == format
                FilterChip(
                  selected = isSelected,
                  onClick = { selectedFormat = format },
                  label = { Text(format.label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = DarkOnSurface
                  ),
                  shape = RoundedCornerShape(8.dp),
                  border = FilterChipDefaults.filterChipBorder(
                    borderColor = DarkOutlineVariant,
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                    enabled = true,
                    selected = isSelected
                  )
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Download button (Step 2)
            Button(
              onClick = {
                val fmt = selectedFormat ?: info.formats.first()
                val isAudio = fmt.label.contains("Audio", ignoreCase = true)
                viewModel.download(fmt.formatId, isAudio, isPlaylist)
              },
              modifier = Modifier.fillMaxWidth().height(48.dp),
              shape = RoundedCornerShape(12.dp),
              enabled = true,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = Color.White
              )
            ) {
              Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                "Download ${selectedFormat?.label ?: "Best Quality"}",
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // ── Playlist Selection (Step 2 - Alternative) ──
    if (state is DownloadState.PlaylistReady) {
      val items = (state as DownloadState.PlaylistReady).items
      val visibleItems = items.take(playlistLimit)
      
      item {
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("PLAYLIST (${items.size} items)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp)
              TextButton(onClick = { 
                if (selectedPlaylistItems.size == items.size) {
                    selectedPlaylistItems.clear()
                } else {
                    selectedPlaylistItems.clear()
                    selectedPlaylistItems.addAll(items.map { it.id })
                }
              }) {
                Text(if (selectedPlaylistItems.size == items.size) "Deselect All" else "Select All", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            // Download Buttons Moved to Top
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = {
                    val selectedList = items.filter { selectedPlaylistItems.contains(it.id) }
                    if (selectedList.isNotEmpty()) {
                        viewModel.downloadMultiple(selectedList, isAudio = false)
                    }
                  },
                  modifier = Modifier.weight(1f).height(48.dp),
                  shape = RoundedCornerShape(12.dp),
                  enabled = selectedPlaylistItems.isNotEmpty(),
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = Color.White)
                ) {
                  Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Video (${selectedPlaylistItems.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                
                Button(
                  onClick = {
                    val selectedList = items.filter { selectedPlaylistItems.contains(it.id) }
                    if (selectedList.isNotEmpty()) {
                        viewModel.downloadMultiple(selectedList, isAudio = true)
                    }
                  },
                  modifier = Modifier.weight(1f).height(48.dp),
                  shape = RoundedCornerShape(12.dp),
                  enabled = selectedPlaylistItems.isNotEmpty(),
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = Color.White)
                ) {
                  Icon(Icons.Default.AudioFile, null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Audio (${selectedPlaylistItems.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.heightIn(max = 400.dp).fillMaxWidth()) {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(visibleItems) { playlistItem ->
                        val isSelected = selectedPlaylistItems.contains(playlistItem.id)
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (isSelected) selectedPlaylistItems.remove(playlistItem.id)
                                else selectedPlaylistItems.add(playlistItem.id)
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked) selectedPlaylistItems.add(playlistItem.id)
                                    else selectedPlaylistItems.remove(playlistItem.id)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                            )
                            Text(playlistItem.title, fontSize = 13.sp, color = DarkOnSurface, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        }
                    }
                    
                    if (playlistLimit < items.size) {
                        item {
                            TextButton(
                                onClick = { playlistLimit += 10 },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                Text("Load More", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // ── Download Progress ──
    if (activeJobs.isNotEmpty()) {
      item {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Active Downloads", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurface)
            TextButton(
                onClick = { DownloadManager.clearCompleted() },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(24.dp)
            ) {
                Text("Clear Done", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
      }

      items(activeJobs) { job ->
        val animatedProgress by animateFloatAsState(targetValue = job.progress, animationSpec = tween(300))
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, GlowCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(
                job.title, 
                fontSize = 14.sp, 
                color = if (job.state == DownloadJobState.ERROR) DarkError else MaterialTheme.colorScheme.primary, 
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
              )
              if (job.state == DownloadJobState.DOWNLOADING || job.state == DownloadJobState.QUEUED) {
                  Text("${(job.progress * 100).toInt()}%", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              } else if (job.state == DownloadJobState.SUCCESS) {
                  Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              } else {
                  Icon(Icons.Default.Error, null, tint = DarkError, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
              progress = { animatedProgress },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
              color = if (job.state == DownloadJobState.ERROR) DarkError else MaterialTheme.colorScheme.primary, 
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (job.statusMessage.isNotBlank()) {
              Text(
                  if (job.state == DownloadJobState.ERROR) job.error ?: "Error" else job.statusMessage, 
                  fontSize = 11.sp, 
                  color = if (job.state == DownloadJobState.ERROR) DarkError else DarkOnSurfaceVariant, 
                  modifier = Modifier.padding(top = 8.dp), 
                  maxLines = 1, 
                  overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }

    // ── Error from ViewModel (e.g. failed to fetch info) ──
    if (state is DownloadState.Error) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, DarkError.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = DarkErrorContainer.copy(alpha = 0.15f))
        ) {
          Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ErrorOutline, null, tint = DarkError, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text((state as DownloadState.Error).message, color = DarkError, fontSize = 13.sp, modifier = Modifier.weight(1f))
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // Footer
    item {
      Spacer(modifier = Modifier.height(24.dp))
      Text("Supports YouTube, Instagram, Twitter & 1000+ sites", fontSize = 11.sp, color = DarkOutline)
      Spacer(modifier = Modifier.height(120.dp)) // Extra padding so it's not hidden by bottom nav
    }
  }
}

// ═══════════════════════════════════════════════════════
// File Manager Tab
// ═══════════════════════════════════════════════════════

@Composable
fun FileManagerTab(
    viewModel: FileManagerViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onItemClick: ((androidx.navigation3.runtime.NavKey) -> Unit)? = null
) {
  val downloads by viewModel.downloads.collectAsState()
  val context = LocalContext.current

  LaunchedEffect(Unit) {
      kotlinx.coroutines.delay(400) // delay to avoid transition lag
      viewModel.loadFiles()
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text("Downloads", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurface)
          Text("DownloaderApp folder", fontSize = 12.sp, color = DarkOnSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        }
        IconButton(onClick = { viewModel.loadFiles() }) {
          Icon(Icons.Default.Refresh, "Refresh", tint = MaterialTheme.colorScheme.primary)
        }
      }
    }

    HorizontalDivider(color = DarkOutlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)

    if (downloads.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(64.dp), tint = DarkOutline)
          Spacer(modifier = Modifier.height(16.dp))
          Text("No downloads yet", fontSize = 16.sp, color = DarkOnSurfaceVariant, fontWeight = FontWeight.Medium)
          Text("Downloaded files will appear here", fontSize = 13.sp, color = DarkOutline, modifier = Modifier.padding(top = 4.dp))
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(downloads.size) { index ->
          val item = downloads[index]
          FileItem(
              name = item.name, 
              size = item.sizeStr,
              path = item.path,
              onDelete = { viewModel.deleteDownload(item.path) },
              onRename = { newName -> viewModel.renameFile(item.path, newName) },
              onPlay = { 
                  onItemClick?.invoke(com.example.downloader.PlayerNav(path = item.path, name = item.name))
              }
          )
        }
      }
    }
  }
}

@Composable
fun FileItem(
    name: String, 
    size: String, 
    path: String,
    onDelete: () -> Unit,
    onRename: (String) -> Unit,
    onPlay: () -> Unit
) {
  var showMenu by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showRenameDialog by remember { mutableStateOf(false) }
  val context = LocalContext.current

  if (showDeleteDialog) {
      AlertDialog(
          onDismissRequest = { showDeleteDialog = false },
          title = { Text("Delete File") },
          text = { Text("Are you sure you want to delete '$name'?") },
          confirmButton = {
              TextButton(onClick = { onDelete(); showDeleteDialog = false }) { Text("Delete", color = DarkError) }
          },
          dismissButton = {
              TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = DarkOnSurface) }
          },
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          titleContentColor = DarkOnSurface,
          textContentColor = DarkOnSurfaceVariant
      )
  }

  if (showRenameDialog) {
      var newName by remember { mutableStateOf(name) }
      AlertDialog(
          onDismissRequest = { showRenameDialog = false },
          title = { Text("Rename File") },
          text = {
              OutlinedTextField(
                  value = newName,
                  onValueChange = { newName = it },
                  singleLine = true,
                  colors = OutlinedTextFieldDefaults.colors(
                      focusedTextColor = DarkOnSurface,
                      unfocusedTextColor = DarkOnSurface
                  )
              )
          },
          confirmButton = {
              TextButton(onClick = { onRename(newName); showRenameDialog = false }) { Text("Rename", color = MaterialTheme.colorScheme.primary) }
          },
          dismissButton = {
              TextButton(onClick = { showRenameDialog = false }) { Text("Cancel", color = DarkOnSurface) }
          },
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          titleContentColor = DarkOnSurface
      )
  }

  Card(
    modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
  ) {
    Row(
      modifier = Modifier
        .clickable { onPlay() }
        .padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          if (name.endsWith(".mp3") || name.endsWith(".m4a") || name.endsWith(".opus")) Icons.Default.MusicNote else Icons.Default.OndemandVideo,
          null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(name, fontWeight = FontWeight.Medium, color = DarkOnSurface, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(2.dp))
        Text(size, fontSize = 12.sp, color = DarkOnSurfaceVariant)
      }
      
      Box {
          IconButton(onClick = { showMenu = true }) {
              Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = DarkOnSurfaceVariant)
          }
          DropdownMenu(
              expanded = showMenu,
              onDismissRequest = { showMenu = false },
              modifier = Modifier.background(DarkSurfaceContainerHigh)
          ) {
              DropdownMenuItem(
                  text = { Text("Rename", color = DarkOnSurface) },
                  onClick = { showMenu = false; showRenameDialog = true }
              )
              DropdownMenuItem(
                  text = { Text("Delete", color = DarkError) },
                  onClick = { showMenu = false; showDeleteDialog = true }
              )
          }
      }
    }
  }
}
