package com.example.downloader.ui.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import coil.compose.AsyncImage
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.roundToInt
import com.example.downloader.theme.*
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.downloader.data.DownloadManager
import com.example.downloader.data.DownloadJobState
import com.example.downloader.data.AppSettings
import kotlinx.coroutines.launch
import java.io.File
import com.example.downloader.ui.components.NeonAlertDialog
import com.example.downloader.ui.components.NeonDialogType
import coil.compose.AsyncImage
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.downloader.R

@Composable
fun MainScreen(
  sharedUrl: String? = null,
  onItemClick: ((androidx.navigation3.runtime.NavKey) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var selectedTabIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val appSettings = remember { AppSettings(context) }
  val mascotAvatar by appSettings.mascotAvatarFlow.collectAsState(initial = "sidebar_mascot")
  
  val mascotResId = when (mascotAvatar) {
      "mascot_kawaii" -> R.drawable.mascot_kawaii
      "chibi_luffy" -> R.drawable.chibi_luffy
      "chibi_zoro" -> R.drawable.chibi_zoro
      "chibi_naruto" -> R.drawable.chibi_naruto
      "chibi_kakashi" -> R.drawable.chibi_kakashi
      "chibi_goku" -> R.drawable.chibi_goku
      "chibi_vegeta" -> R.drawable.chibi_vegeta
      "chibi_paimon" -> R.drawable.chibi_paimon
      "chibi_zhongli" -> R.drawable.chibi_zhongli
      "chibi_march7th" -> R.drawable.chibi_march7th
      "chibi_kafka" -> R.drawable.chibi_kafka
      "chibi_rover_wuwa" -> R.drawable.chibi_rover_wuwa
      else -> R.drawable.sidebar_mascot
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled = selectedTabIndex != 1 || drawerState.isOpen,
    drawerContent = {
      ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        GlassBorder.copy(alpha = 0.3f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp)
            )
      ) {
        // ── Header with Anime Mascot ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = mascotResId),
                        contentDescription = "NeonLoad Mascot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        "NeonLoad",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        "Media Downloader",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            thickness = 0.5.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(12.dp))

        // ── Navigation Section ──
        Text(
            "NAVIGATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        @Composable
        fun NeonDrawerItem(
            label: String,
            icon: androidx.compose.ui.graphics.vector.ImageVector,
            isSelected: Boolean,
            onClick: () -> Unit
        ) {
            val bgAlpha by animateFloatAsState(
                targetValue = if (isSelected) 0.15f else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "bgAlpha"
            )
            val barWidth by animateDpAsState(
                targetValue = if (isSelected) 3.dp else 0.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "barWidth"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = bgAlpha))
                    .clickable { onClick() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Active glow bar
                Box(
                    modifier = Modifier
                        .width(barWidth)
                        .height(20.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.width(if (isSelected) 12.dp else 16.dp))
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    label,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        NeonDrawerItem(
            label = "History",
            icon = Icons.Default.History,
            isSelected = selectedTabIndex == 4,
            onClick = {
                scope.launch { drawerState.close() }
                selectedTabIndex = 4
            }
        )

        Spacer(Modifier.height(8.dp))

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
            thickness = 0.5.dp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(8.dp))

        // ── Preferences Section ──
        Text(
            "PREFERENCES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        NeonDrawerItem(
            label = "Settings",
            icon = Icons.Default.Settings,
            isSelected = selectedTabIndex == 3,
            onClick = {
                scope.launch { drawerState.close() }
                selectedTabIndex = 3
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        // ── Footer ──
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
            thickness = 0.5.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "v1.0.0 • NeonLoad",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
      }
    }
  ) {
    Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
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
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
        NavigationBarItem(
          selected = selectedTabIndex == 1,
          onClick = { selectedTabIndex = 1 },
          icon = {
            Icon(
              if (selectedTabIndex == 1) Icons.Filled.Language else Icons.Outlined.Language,
              contentDescription = "Browser"
            )
          },
          label = { Text("Browser", fontSize = 11.sp, letterSpacing = 0.5.sp) },
          colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
        NavigationBarItem(
          selected = selectedTabIndex == 2,
          onClick = { selectedTabIndex = 2 },
          icon = {
            Icon(
              if (selectedTabIndex == 2) Icons.Filled.Folder else Icons.Outlined.Folder,
              contentDescription = "Files"
            )
          },
          label = { Text("Files", fontSize = 11.sp, letterSpacing = 0.5.sp) },
          colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background)
    ) {
      var browserUrlToFetch by remember { mutableStateOf<String?>(null) }
      
      if (selectedTabIndex == 0) {
          DownloaderTab(sharedUrl = browserUrlToFetch ?: sharedUrl, onOpenDrawer = { scope.launch { drawerState.open() } })
      }
      
      // Keep BrowserTab in composition to preserve WebView state
      Box(
          modifier = Modifier
              .fillMaxSize()
              .alpha(if (selectedTabIndex == 1) 1f else 0f)
              .let { if (selectedTabIndex == 1) it else it.offset(x = 10000.dp) }
      ) {
          BrowserTab(
              onOpenDrawer = { scope.launch { drawerState.open() } },
              onDownloadRequested = { url ->
                  browserUrlToFetch = url
                  selectedTabIndex = 0
              }
          )
      }
      
      if (selectedTabIndex == 2) {
          FileManagerTab(onOpenDrawer = { scope.launch { drawerState.open() } }, onItemClick = onItemClick)
      }
      
      if (selectedTabIndex == 3) {
          SettingsTab(onOpenDrawer = { scope.launch { drawerState.open() } })
      }

      if (selectedTabIndex == 4) {
          HistoryTab(onOpenDrawer = { scope.launch { drawerState.open() } })
      }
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
    onOpenDrawer: () -> Unit = {},
    viewModel: DownloaderViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
  var urlText by remember { mutableStateOf(sharedUrl ?: "") }
  var selectedFormat by remember { mutableStateOf<FormatOption?>(null) }
  var isPlaylist by remember { mutableStateOf(false) }
  var isAudioOnly by remember { mutableStateOf(false) }
  val selectedPlaylistItems = remember { androidx.compose.runtime.mutableStateListOf<String>() }
  var playlistLimit by remember { mutableStateOf(10) }

  val state by viewModel.state.collectAsState()
  val activeJobs by DownloadManager.jobs.collectAsState()

  // Automatically fetch if a URL was shared
  LaunchedEffect(sharedUrl) {
      if (!sharedUrl.isNullOrBlank()) {
          urlText = sharedUrl
          viewModel.reset()
          viewModel.fetchInfo(sharedUrl)
      }
  }

  Column(modifier = Modifier.fillMaxSize()) {
      // Top Bar with Hamburger
      Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onOpenDrawer) {
              Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
          }
          Spacer(modifier = Modifier.weight(1f))
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        item {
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
      Text("NeonLoad", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, letterSpacing = (-0.5).sp)
      Text("Paste a URL to get started", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
    }

    // ── URL Input Card ──
    item {
      Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text("MEDIA URL", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 8.dp))

          OutlinedTextField(
            value = urlText,
            onValueChange = { 
                urlText = it 
                if (state is DownloadState.InfoReady || state is DownloadState.PlaylistReady) {
                    viewModel.reset()
                }
            },
            placeholder = { Text("https://youtube.com/watch?v=", color = MaterialTheme.colorScheme.outline) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = state !is DownloadState.FetchingInfo,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              cursorColor = MaterialTheme.colorScheme.primary,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Link, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) },
            trailingIcon = {
                if (urlText.isNotEmpty()) {
                    IconButton(onClick = { 
                        urlText = "" 
                        viewModel.reset()
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
          )
          
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
              Checkbox(
                  checked = isPlaylist, 
                  onCheckedChange = { isPlaylist = it }, 
                  colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary, uncheckedColor = MaterialTheme.colorScheme.outlineVariant)
              )
              Text("Download as Playlist", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              
              Spacer(modifier = Modifier.width(16.dp))
              
              Checkbox(
                  checked = isAudioOnly, 
                  onCheckedChange = { isAudioOnly = it }, 
                  colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary, uncheckedColor = MaterialTheme.colorScheme.outlineVariant)
              )
              Text("Audio Only", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text("Fetching video info...", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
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
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )

            // Duration
            if (info.duration != null) {
              Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(info.duration, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quality label
            Text("SELECT QUALITY", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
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
                    labelColor = MaterialTheme.colorScheme.onSurface
                  ),
                  shape = RoundedCornerShape(8.dp),
                  border = FilterChipDefaults.filterChipBorder(
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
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
                val isAudio = isAudioOnly || fmt.label.contains("Audio", ignoreCase = true)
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
      val playlistState = state as DownloadState.PlaylistReady
      val items = playlistState.items
      val isStillLoading = playlistState.isStillLoading
      val visibleItems = items.take(playlistLimit)
      
      item {
        Card(
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text("PLAYLIST (${items.size} items)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                if (isStillLoading) {
                  Spacer(modifier = Modifier.width(8.dp))
                  CircularProgressIndicator(modifier = Modifier.size(14.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                }
              }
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
                            Text(playlistItem.title, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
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

                    if (isStillLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Loading more videos...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text("Active Downloads", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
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
                color = if (job.state == DownloadJobState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, 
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
                  Icon(Icons.Default.Error, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
              progress = { animatedProgress },
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
              color = if (job.state == DownloadJobState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, 
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (job.statusMessage.isNotBlank()) {
              Text(
                  if (job.state == DownloadJobState.ERROR) job.error ?: "Error" else job.statusMessage, 
                  fontSize = 11.sp, 
                  color = if (job.state == DownloadJobState.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, 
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
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
        ) {
          Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text((state as DownloadState.Error).message, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.weight(1f))
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    // Footer
    item {
      Spacer(modifier = Modifier.height(24.dp))
      Text("Supports YouTube, Instagram, Twitter & 1000+ sites", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(120.dp)) // Extra padding so it's not hidden by bottom nav
    }
  }
  }
}

// ═══════════════════════════════════════════════════════
// File Manager Tab
// ═══════════════════════════════════════════════════════

@Composable
fun FileManagerTab(
    onOpenDrawer: () -> Unit = {},
    viewModel: FileManagerViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onItemClick: ((androidx.navigation3.runtime.NavKey) -> Unit)? = null
) {
  val files by viewModel.files.collectAsState()
  val mediaItems by viewModel.mediaItems.collectAsState()
  val currentPath by viewModel.currentPath.collectAsState()
  val context = LocalContext.current
  var selectedFileTab by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(0) }

  LaunchedEffect(Unit) {
      kotlinx.coroutines.delay(400) // delay to avoid transition lag
      viewModel.loadFiles()
      viewModel.loadAllMedia()
  }

  BackHandler(enabled = currentPath != viewModel.rootDir.absolutePath) {
      viewModel.navigateUp()
  }

  Column(modifier = Modifier.fillMaxSize()) {
    if (selectedFileTab == 0) {
      Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (currentPath == viewModel.rootDir.absolutePath) {
              IconButton(onClick = onOpenDrawer, modifier = Modifier.padding(end = 8.dp)) {
                  Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
              }
          } else {
              IconButton(onClick = { viewModel.navigateUp() }, modifier = Modifier.padding(end = 8.dp)) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
              }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(if (currentPath == viewModel.rootDir.absolutePath) "Internal Storage" else File(currentPath).name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (currentPath == viewModel.rootDir.absolutePath) "Root folder" else "Folder", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
          }
          IconButton(onClick = { viewModel.loadFiles() }) {
            Icon(Icons.Default.Refresh, "Refresh", tint = MaterialTheme.colorScheme.primary)
          }
        }
      }
    } else {
      Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onOpenDrawer, modifier = Modifier.padding(end = 8.dp)) {
              Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("All Media", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("Videos and Music", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
          }
          IconButton(onClick = { viewModel.loadAllMedia() }) {
            Icon(Icons.Default.Refresh, "Refresh", tint = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }

    TabRow(
        selectedTabIndex = selectedFileTab,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.primary,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedFileTab]),
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        Tab(
            selected = selectedFileTab == 0,
            onClick = { selectedFileTab = 0 },
            text = { Text("Folders", color = if (selectedFileTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selectedFileTab == 0) FontWeight.Bold else FontWeight.Normal) }
        )
        Tab(
            selected = selectedFileTab == 1,
            onClick = { selectedFileTab = 1 },
            text = { Text("Media", color = if (selectedFileTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selectedFileTab == 1) FontWeight.Bold else FontWeight.Normal) }
        )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)

    if (selectedFileTab == 0) {
        if (files.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
              Spacer(modifier = Modifier.height(16.dp))
              Text("Empty Folder", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
              Text("No files found here", fontSize = 13.sp, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 4.dp))
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(files, key = { it.path }) { file ->
              FileItem(
                  name = file.name, 
                  size = file.sizeStr,
                  path = file.path,
                  isDirectory = file.isDirectory,
                  onDelete = { viewModel.deleteFile(file.path) },
                  onPlay = { 
                      if (file.isDirectory) {
                          viewModel.navigateTo(file.path)
                      } else if (file.name.endsWith(".mp3") || file.name.endsWith(".m4a") || file.name.endsWith(".opus")) {
                          onItemClick?.invoke(com.example.downloader.MusicPlayerNav(path = file.path, name = file.name))
                      } else if (file.name.endsWith(".mp4") || file.name.endsWith(".mkv") || file.name.endsWith(".webm")) {
                          onItemClick?.invoke(com.example.downloader.PlayerNav(path = file.path, name = file.name))
                      } else {
                          val intent = Intent(Intent.ACTION_VIEW)
                          val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", File(file.path))
                          intent.setDataAndType(uri, "*/*")
                          intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                          try { context.startActivity(intent) } catch (e: Exception) {}
                      }
                  }
              )
            }
          }
        }
    } else {
        if (mediaItems.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(Icons.Default.OndemandVideo, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
              Spacer(modifier = Modifier.height(16.dp))
              Text("No Media", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(mediaItems, key = { it.id }) { item ->
              FileItem(
                  name = item.title, 
                  size = "${item.duration / 1000}s",
                  path = item.path,
                  isDirectory = false,
                  onDelete = { viewModel.deleteFile(item.path) },
                  onPlay = { 
                      if (item.isAudio) {
                          onItemClick?.invoke(com.example.downloader.MusicPlayerNav(path = item.path, name = item.title))
                      } else {
                          onItemClick?.invoke(com.example.downloader.PlayerNav(path = item.path, name = item.title))
                      }
                  }
              )
            }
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
    isDirectory: Boolean,
    onDelete: () -> Unit,
    onPlay: () -> Unit
) {
  var showMenu by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }
  val context = LocalContext.current

  if (showDeleteDialog) {
      NeonAlertDialog(
          visible = true,
          onDismiss = { showDeleteDialog = false },
          type = NeonDialogType.DANGER,
          icon = Icons.Default.Delete,
          title = "Delete File",
          message = "Are you sure you want to delete '$name'? This action cannot be undone.",
          confirmText = "Delete",
          dismissText = "Cancel",
          onConfirm = { onDelete(); showDeleteDialog = false }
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
        MediaThumbnail(path = path, isDirectory = isDirectory, name = name)
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(name, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (!isDirectory) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(size, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      
      val isMedia = remember(name, isDirectory) {
          !isDirectory && (
              name.endsWith(".mp3", true) || name.endsWith(".m4a", true) || name.endsWith(".opus", true) ||
              name.endsWith(".wav", true) || name.endsWith(".aac", true) || name.endsWith(".flac", true) ||
              name.endsWith(".mp4", true) || name.endsWith(".mkv", true) || name.endsWith(".webm", true) ||
              name.endsWith(".avi", true) || name.endsWith(".mov", true) || name.endsWith(".3gp", true)
          )
      }

      if (isMedia) {
          Box {
              IconButton(onClick = { showMenu = true }) {
                  Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              DropdownMenu(
                  expanded = showMenu,
                  onDismissRequest = { showMenu = false },
                  modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
              ) {
                  DropdownMenuItem(
                      text = { Text("Share", color = MaterialTheme.colorScheme.onSurface) },
                      onClick = {
                        showMenu = false
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                          type = if (name.endsWith(".mp3", true) || name.endsWith(".m4a", true) || name.endsWith(".opus", true) || name.endsWith(".wav", true)) "audio/*" else "video/*"
                          val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", File(path))
                          putExtra(Intent.EXTRA_STREAM, uri)
                          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Media"))
                      },
                      leadingIcon = { Icon(Icons.Default.Share, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                  )
                  DropdownMenuItem(
                      text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                      onClick = { showMenu = false; showDeleteDialog = true },
                      leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                  )
              }
          }
      }
    }
  }
}

// ═══════════════════════════════════════════════════════
// Browser Tab
// ═══════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserTab(
    onOpenDrawer: () -> Unit = {},
    onDownloadRequested: (String) -> Unit
) {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val customBookmarks by appSettings.customBookmarksFlow.collectAsState(initial = emptySet())
    val coroutineScope = rememberCoroutineScope()

    var webView: WebView? by remember { mutableStateOf(null) }
    var currentUrl by remember { mutableStateOf<String?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showAddBookmarkDialog by remember { mutableStateOf(false) }
    var showDeleteBookmarkDialog by remember { mutableStateOf<String?>(null) }
    
    // Fullscreen video state
    var fullScreenView by remember { mutableStateOf<android.view.View?>(null) }
    var customViewCallback by remember { mutableStateOf<android.webkit.WebChromeClient.CustomViewCallback?>(null) }

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    BackHandler(enabled = canGoBack || currentUrl != null || fullScreenView != null) {
        if (fullScreenView != null) {
            customViewCallback?.onCustomViewHidden()
        } else if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            currentUrl = null
            webView?.loadUrl("about:blank")
            canGoBack = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentUrl == null) {
            // ── HUB STATE ──
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar with Hamburger
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Text("Media Hub", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Select a site or add your own", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 24.dp))
                
                val defaultSites = listOf(
                    "YouTube" to "https://m.youtube.com",
                    "Instagram" to "https://www.instagram.com",
                    "Facebook" to "https://m.facebook.com",
                    "Twitter / X" to "https://twitter.com"
                )
                val allSites = defaultSites.map { Triple(it.first, it.second, null as String?) } + customBookmarks.map { 
                    val parts = it.split("|", limit = 2)
                    Triple(if (parts.size == 2) parts[0] else "Custom", if (parts.size == 2) parts[1] else it, it) 
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(allSites) { site ->
                        AppCard(
                            name = site.first, 
                            url = site.second, 
                            onClick = { currentUrl = site.second },
                            onLongClick = {
                                if (site.third != null) {
                                    showDeleteBookmarkDialog = site.third
                                }
                            }
                        )
                    }
                    item {
                        AppCard(name = "Add Custom", url = "", isAdd = true, onClick = { showAddBookmarkDialog = true })
                    }
                }
            }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { 
                        currentUrl = null
                        webView?.loadUrl("about:blank") 
                    }) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        text = webView?.url ?: currentUrl ?: "",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = {
                        webView?.url?.let {
                            val clipBoard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipBoard.setPrimaryClip(android.content.ClipData.newPlainText("URL", it))
                            android.widget.Toast.makeText(context, "Link Copied!", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                AndroidView(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"
                            webViewClient = object : WebViewClient() {
                                override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                    super.doUpdateVisitedHistory(view, url, isReload)
                                    canGoBack = view?.canGoBack() ?: false
                                }
                                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                                    val requestUrl = request?.url?.toString() ?: return false
                                    
                                    if (requestUrl.startsWith("http://") || requestUrl.startsWith("https://")) {
                                        return false // Let WebView handle normal web links
                                    }
                                    
                                    // Handle intent:// and other custom schemes
                                    try {
                                        val intent = android.content.Intent.parseUri(requestUrl, android.content.Intent.URI_INTENT_SCHEME)
                                        
                                        // If the intent has a browser fallback URL, load it instead of failing
                                        val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                                        if (fallbackUrl != null) {
                                            view?.loadUrl(fallbackUrl)
                                            return true
                                        }
                                        
                                        // Optionally try launching the app if installed
                                        ctx.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        // Ignore parsing errors and just swallow the unsupported scheme
                                        return true 
                                    }
                                }
                            }
                            webChromeClient = object : android.webkit.WebChromeClient() {
                                override fun onShowCustomView(view: android.view.View?, callback: CustomViewCallback?) {
                                    super.onShowCustomView(view, callback)
                                    fullScreenView = view
                                    customViewCallback = callback
                                }
                                override fun onHideCustomView() {
                                    super.onHideCustomView()
                                    fullScreenView = null
                                    customViewCallback = null
                                }
                            }
                            loadUrl(currentUrl!!)
                            webView = this
                        }
                    },
                    update = {
                        webView = it
                        if (it.url != currentUrl && it.url != "about:blank" && currentUrl != null) {
                            if (it.url == null) it.loadUrl(currentUrl!!)
                        }
                    }
                )
            }

            // Draggable FAB position
            var fabOffsetX by remember { mutableStateOf(0f) }
            var fabOffsetY by remember { mutableStateOf(0f) }

            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset { IntOffset(fabOffsetX.roundToInt(), fabOffsetY.roundToInt()) }
                    .padding(24.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            fabOffsetX += dragAmount.x
                            fabOffsetY += dragAmount.y
                        }
                    }
            ) {
                Icon(Icons.Default.Download, contentDescription = "Open Downloader")
            }
        }

        // Mini Downloader Bottom Sheet
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = bottomSheetState,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                // Strip the playlist flag to force single video download if we have a URL
                val cleanUrl = webView?.url?.let { url ->
                    url.replace(Regex("&list=[^&]*"), "").replace(Regex("\\?list=[^&]*&"), "?").replace(Regex("\\?list=[^&]*$"), "")
                }
                
                // We simply embed the full DownloaderTab inside the bottom sheet!
                // We use Box to give it a bounded height since LazyColumn in BottomSheet needs bounds
                Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f)) {
                    DownloaderTab(sharedUrl = cleanUrl)
                }
            }
        }

        // Add Bookmark Dialog
        if (showAddBookmarkDialog) {
            var newName by remember { mutableStateOf("") }
            var newUrl by remember { mutableStateOf("") }
            NeonAlertDialog(
                visible = true,
                onDismiss = { showAddBookmarkDialog = false },
                type = NeonDialogType.INFO,
                icon = Icons.Default.Bookmark,
                title = "Add Custom Site",
                confirmText = "Save",
                dismissText = "Cancel",
                onConfirm = {
                    if (newName.isNotBlank() && newUrl.isNotBlank()) {
                        coroutineScope.launch {
                            appSettings.addCustomBookmark("$newName|$newUrl")
                        }
                        showAddBookmarkDialog = false
                    }
                },
                content = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = newUrl,
                            onValueChange = { newUrl = it },
                            label = { Text("URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            )
        }
        
        // Delete Bookmark Dialog
        if (showDeleteBookmarkDialog != null) {
            val bookmarkRaw = showDeleteBookmarkDialog!!
            val name = bookmarkRaw.split("|", limit = 2).getOrElse(0) { "Custom" }
            NeonAlertDialog(
                visible = true,
                onDismiss = { showDeleteBookmarkDialog = null },
                type = NeonDialogType.DANGER,
                icon = Icons.Default.Delete,
                title = "Delete Bookmark",
                message = "Are you sure you want to delete '$name'?",
                confirmText = "Delete",
                dismissText = "Cancel",
                onConfirm = { 
                    coroutineScope.launch { appSettings.removeCustomBookmark(bookmarkRaw) }
                    showDeleteBookmarkDialog = null 
                }
            )
        }
        
        // Fullscreen Video Overlay
        if (fullScreenView != null) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { customViewCallback?.onCustomViewHidden() },
                properties = androidx.compose.ui.window.DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    AndroidView(
                        factory = { fullScreenView!! },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

    }
}

@Composable
fun AppCard(name: String, url: String, isAdd: Boolean = false, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            }
            .border(1.dp, if (isAdd) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else GlassBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isAdd) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            } else {
                val domain = try {
                    java.net.URI(url).host ?: url
                } catch (e: Exception) { url }
                val faviconUrl = "https://www.google.com/s2/favicons?domain=$domain&sz=128"

                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    var imageLoadFailed by remember { mutableStateOf(false) }
                    
                    if (imageLoadFailed) {
                        Text(name.take(1).uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    } else {
                        AsyncImage(
                            model = faviconUrl,
                            contentDescription = name,
                            modifier = Modifier.fillMaxSize(),
                            onState = { state -> 
                                if (state is coil.compose.AsyncImagePainter.State.Error) {
                                    imageLoadFailed = true
                                }
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun MediaThumbnail(path: String, isDirectory: Boolean, name: String) {
    if (isDirectory) {
        Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        return
    }

    val context = LocalContext.current
    val isAudio = name.endsWith(".mp3", true) || name.endsWith(".m4a", true) || name.endsWith(".opus", true)

    if (isAudio) {
        var albumArt by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
        LaunchedEffect(path) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val retriever = android.media.MediaMetadataRetriever()
                    retriever.setDataSource(path)
                    val art = retriever.embeddedPicture
                    if (art != null) {
                        albumArt = android.graphics.BitmapFactory.decodeByteArray(art, 0, art.size)
                    }
                    retriever.release()
                } catch (e: Exception) { }
            }
        }

        if (albumArt != null) {
            androidx.compose.foundation.Image(
                bitmap = albumArt!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
    } else {
        val imageLoader = remember(context) {
            coil.ImageLoader.Builder(context)
                .components {
                    add(coil.decode.VideoFrameDecoder.Factory())
                }
                .build()
        }
        coil.compose.AsyncImage(
            model = java.io.File(path),
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}


