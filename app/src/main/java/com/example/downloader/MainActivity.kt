package com.example.downloader

import android.os.Bundle
import android.util.Log

import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.downloader.theme.DownloaderTheme
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.ffmpeg.FFmpeg
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.app.PictureInPictureParams
import android.util.Rational
import android.os.Build

class MainActivity : FragmentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Initialize YoutubeDL and FFmpeg
    try {
        YoutubeDL.getInstance().init(application)
        FFmpeg.getInstance().init(application)
        Log.d("DownloaderApp", "YoutubeDL/FFmpeg initialized successfully")
    } catch (e: Exception) {
        Log.e("DownloaderApp", "Failed to initialize YoutubeDL/FFmpeg", e)
    }

    // Update yt-dlp binary in the background (required for downloads to work)
    CoroutineScope(Dispatchers.IO).launch {
        try {
            YoutubeDL.getInstance().updateYoutubeDL(application, YoutubeDL.UpdateChannel._STABLE)
            Log.d("DownloaderApp", "YoutubeDL updated successfully")
        } catch (e: Exception) {
            Log.e("DownloaderApp", "Failed to update YoutubeDL (may already be up to date)", e)
        }
    }

    enableEdgeToEdge()
    setContent {
      var sharedUrl: String? = null
      if (intent?.action == android.content.Intent.ACTION_SEND && intent.type == "text/plain") {
          sharedUrl = intent.getStringExtra(android.content.Intent.EXTRA_TEXT)
      }

      val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
          arrayOf(
              android.Manifest.permission.READ_MEDIA_VIDEO,
              android.Manifest.permission.READ_MEDIA_AUDIO,
              android.Manifest.permission.POST_NOTIFICATIONS
          )
      } else {
          arrayOf(
              android.Manifest.permission.READ_EXTERNAL_STORAGE,
              android.Manifest.permission.WRITE_EXTERNAL_STORAGE
          )
      }

      val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
          contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
      ) { _ -> }

      androidx.compose.runtime.LaunchedEffect(Unit) {
          permissionLauncher.launch(permissions)
      }

      val context = LocalContext.current
      val appSettings = remember { com.example.downloader.data.AppSettings(context) }
      val themeColor by appSettings.themeColorFlow.collectAsState(initial = "Cyan")
      val themeMode by appSettings.themeModeFlow.collectAsState(initial = "System")
      
      val isDarkTheme = when (themeMode) {
          "Light" -> false
          "Dark" -> true
          else -> androidx.compose.foundation.isSystemInDarkTheme()
      }

      DownloaderTheme(themeColor = themeColor, isDarkTheme = isDarkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          MainNavigation(sharedUrl = sharedUrl)
        }
      }
    }
  }

  // Handle PiP automatically when leaving the app if in PlayerScreen
  override fun onUserLeaveHint() {
      super.onUserLeaveHint()
      // Since we don't easily know if PlayerScreen is open globally, we rely on a flag or we can just try to enter PiP 
      // if we want to. However, it's better to let PlayerScreen tell us, or we provide a PiP button.
      // Let's rely on a static/singleton state or we can just pass a callback to PlayerScreen.
      // A simple way is to use a mutable state or let PlayerScreen register a listener.
      onUserLeaveHintCallback?.invoke()
  }

  companion object {
      var onUserLeaveHintCallback: (() -> Unit)? = null
  }
}
