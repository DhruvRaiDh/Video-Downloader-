package com.example.downloader

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.downloader.ui.main.MainScreen

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.downloader.data.AppSettings
import com.example.downloader.ui.main.AppLockScreen

@Composable
fun MainNavigation(sharedUrl: String? = null) {
  val context = LocalContext.current
  val appSettings = remember { AppSettings(context) }
  val isAppLockEnabled by appSettings.isAppLockEnabledFlow.collectAsState(initial = false)
  
  // Track if user has successfully unlocked this session
  var isUnlocked by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

  if (isAppLockEnabled && !isUnlocked) {
      AppLockScreen(onUnlockSuccess = { isUnlocked = true })
  } else {
      val backStack = rememberNavBackStack(Main)

      NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider =
          entryProvider {
            entry<Main> {
              MainScreen(sharedUrl = sharedUrl, onItemClick = { navKey -> backStack.add(navKey) }, modifier = Modifier.safeDrawingPadding().padding(16.dp))
            }
            entry<PlayerNav> {
              val nav = it as PlayerNav
              com.example.downloader.ui.main.PlayerScreen(
                  filePath = nav.path,
                  fileName = nav.name,
                  onBack = { backStack.removeLastOrNull() }
              )
            }
            entry<MusicPlayerNav> {
              val nav = it as MusicPlayerNav
              com.example.downloader.ui.main.MusicPlayerScreen(
                  filePath = nav.path,
                  fileName = nav.name,
                  onBack = { backStack.removeLastOrNull() }
              )
            }
          },
      )
  }
}
