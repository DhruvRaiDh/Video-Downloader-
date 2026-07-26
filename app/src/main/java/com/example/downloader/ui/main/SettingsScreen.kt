package com.example.downloader.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import com.example.downloader.data.AppSettings
import com.example.downloader.theme.*
import com.example.downloader.ui.components.NeonAlertDialog
import com.example.downloader.ui.components.NeonDialogType
import kotlinx.coroutines.launch

enum class SettingsPage { Main, Security, Network, Appearance, Downloads }

@Composable
fun SettingsTab(onOpenDrawer: () -> Unit = {}) {
    var currentPage by remember { mutableStateOf(SettingsPage.Main) }
    
    BackHandler(enabled = currentPage != SettingsPage.Main) {
        currentPage = SettingsPage.Main
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage == SettingsPage.Main) {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.padding(end = 8.dp)) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
                    }
                } else {
                    IconButton(onClick = { currentPage = SettingsPage.Main }, modifier = Modifier.padding(end = 8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Column {
                    Text(
                        text = when (currentPage) {
                            SettingsPage.Main -> "Settings"
                            SettingsPage.Security -> "Security"
                            SettingsPage.Network -> "Network & Data"
                            SettingsPage.Appearance -> "Appearance"
                            SettingsPage.Downloads -> "Downloads"
                        },
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface
                    )
                    if (currentPage == SettingsPage.Main) {
                        Text("App preferences and security", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)

        Box(modifier = Modifier.fillMaxSize()) {
            when (currentPage) {
                SettingsPage.Main -> SettingsMainMenu(onNavigate = { currentPage = it })
                SettingsPage.Security -> SecuritySettings()
                SettingsPage.Network -> NetworkSettings()
                SettingsPage.Appearance -> AppearanceSettings()
                SettingsPage.Downloads -> DownloadSettings()
            }
        }
    }
}

@Composable
fun SettingsMainMenu(onNavigate: (SettingsPage) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        SettingsCategoryItem(
            icon = Icons.Default.Security,
            title = "Security",
            subtitle = "App lock & Biometrics",
            onClick = { onNavigate(SettingsPage.Security) }
        )
        SettingsCategoryItem(
            icon = Icons.Default.Wifi,
            title = "Network & Data",
            subtitle = "Wi-Fi only, data usage",
            onClick = { onNavigate(SettingsPage.Network) }
        )
        SettingsCategoryItem(
            icon = Icons.Default.Palette,
            title = "Appearance",
            subtitle = "Theme colors",
            onClick = { onNavigate(SettingsPage.Appearance) }
        )
        SettingsCategoryItem(
            icon = Icons.Default.Download,
            title = "Downloads",
            subtitle = "Playlists, History",
            onClick = { onNavigate(SettingsPage.Downloads) }
        )
    }
}

@Composable
fun SettingsCategoryItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() }
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                    Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SecuritySettings() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val coroutineScope = rememberCoroutineScope()
    
    val isAppLockEnabled by appSettings.isAppLockEnabledFlow.collectAsState(initial = false)
    val appLockPassword by appSettings.appLockPasswordFlow.collectAsState(initial = null)
    val isBiometricEnabled by appSettings.isBiometricEnabledFlow.collectAsState(initial = false)

    var showSetPasswordDialog by remember { mutableStateOf(false) }
    var showUpdatePasswordInline by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var updateErrorMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isAppLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen, contentDescription = null, tint = if (isAppLockEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("App Lock", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            Text("Require password to open app", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isAppLockEnabled,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (appLockPassword.isNullOrEmpty()) showSetPasswordDialog = true
                                else coroutineScope.launch { appSettings.setAppLockEnabled(true) }
                            } else coroutineScope.launch { appSettings.setAppLockEnabled(false) }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.surface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }

                if (isAppLockEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showUpdatePasswordInline = !showUpdatePasswordInline }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (showUpdatePasswordInline) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = Brush.linearGradient(listOf(if (showUpdatePasswordInline) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary, if (showUpdatePasswordInline) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.secondary)))
                    ) { Text(if (showUpdatePasswordInline) "Cancel" else "Update Password") }
                    
                    if (showUpdatePasswordInline) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            OutlinedTextField(
                                value = oldPassword,
                                onValueChange = { oldPassword = it },
                                label = { Text("Old Password") },
                                visualTransformation = PasswordVisualTransformation(),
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
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New Password") },
                                visualTransformation = PasswordVisualTransformation(),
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
                            if (updateErrorMsg.isNotEmpty()) {
                                Text(updateErrorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = { showUpdatePasswordInline = false }
                                ) {
                                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (oldPassword != appLockPassword) updateErrorMsg = "Incorrect old password"
                                        else if (newPassword.isEmpty()) updateErrorMsg = "New password cannot be empty"
                                        else {
                                            coroutineScope.launch {
                                                appSettings.setAppLockPassword(newPassword)
                                                showUpdatePasswordInline = false
                                                oldPassword = ""
                                                newPassword = ""
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.background
                                    )
                                ) {
                                    Text("Update", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Biometric Unlock", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                                Text("Use fingerprint or face", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { checked -> coroutineScope.launch { appSettings.setBiometricEnabled(checked) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.surface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkSettings() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val coroutineScope = rememberCoroutineScope()
    val isWifiOnly by appSettings.isWifiOnlyFlow.collectAsState(initial = false)

    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Wi-Fi Only", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            Text("Pause downloads on cellular data", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isWifiOnly,
                        onCheckedChange = { checked -> coroutineScope.launch { appSettings.setWifiOnly(checked) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.surface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
fun AppearanceSettings() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val coroutineScope = rememberCoroutineScope()
    val themeColor by appSettings.themeColorFlow.collectAsState(initial = "Cyan")
    val themeMode by appSettings.themeModeFlow.collectAsState(initial = "System")
    val mascotAvatar by appSettings.mascotAvatarFlow.collectAsState(initial = "sidebar_mascot")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Theme Mode Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Theme Mode", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                        Text("Light, Dark, or System default", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("System", "Light", "Dark").forEach { mode ->
                        val isSelected = themeMode == mode
                        Button(
                            onClick = { coroutineScope.launch { appSettings.setThemeMode(mode) } },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(mode, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                        }
                    }
                }
            }
        }

        // Color Accent Picker Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Accent Color", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                        Text("Choose your preferred neon highlight color", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf(
                        "Cyan" to Color(0xFF4CD7F6),
                        "Orange" to Color(0xFFFF6D00),
                        "Purple" to Color(0xFFD500F9),
                        "Green" to Color(0xFF00E676)
                    ).forEach { (name, color) ->
                        val isSelected = themeColor == name
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { coroutineScope.launch { appSettings.setThemeColor(name) } }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.background,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Mascot Avatar Section
        var showAvatarDialog by remember { mutableStateOf(false) }
        val mascotResId = when (mascotAvatar) {
            "mascot_kawaii" -> com.example.downloader.R.drawable.mascot_kawaii
            "chibi_luffy" -> com.example.downloader.R.drawable.chibi_luffy
            "chibi_zoro" -> com.example.downloader.R.drawable.chibi_zoro
            "chibi_naruto" -> com.example.downloader.R.drawable.chibi_naruto
            "chibi_kakashi" -> com.example.downloader.R.drawable.chibi_kakashi
            "chibi_goku" -> com.example.downloader.R.drawable.chibi_goku
            "chibi_vegeta" -> com.example.downloader.R.drawable.chibi_vegeta
            "chibi_paimon" -> com.example.downloader.R.drawable.chibi_paimon
            "chibi_zhongli" -> com.example.downloader.R.drawable.chibi_zhongli
            "chibi_march7th" -> com.example.downloader.R.drawable.chibi_march7th
            "chibi_kafka" -> com.example.downloader.R.drawable.chibi_kafka
            "chibi_rover_wuwa" -> com.example.downloader.R.drawable.chibi_rover_wuwa
            else -> com.example.downloader.R.drawable.sidebar_mascot
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAvatarDialog = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = mascotResId),
                            contentDescription = "Selected Mascot",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Sidebar Mascot", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                        Text("Tap to change avatar", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Change", tint = MaterialTheme.colorScheme.primary)
            }
        }
        
        NeonAlertDialog(
            visible = showAvatarDialog,
            onDismiss = { showAvatarDialog = false },
            title = "Select Avatar",
            type = NeonDialogType.INFO,
            onConfirm = { showAvatarDialog = false },
            confirmText = "Done",
            showDismissButton = false,
            content = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                    // ── Header Preview exactly matching sidebar ──
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(bottom = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = 2.dp,
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = mascotResId),
                                    contentDescription = "NeonLoad Mascot",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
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
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        data class AvatarCategory(val label: String, val items: List<Pair<String, Int>>)
                        
                        val categories = listOf(
                            AvatarCategory("Original", listOf(
                                "sidebar_mascot" to com.example.downloader.R.drawable.sidebar_mascot,
                                "mascot_kawaii" to com.example.downloader.R.drawable.mascot_kawaii
                            )),
                            AvatarCategory("One Piece", listOf(
                                "chibi_luffy" to com.example.downloader.R.drawable.chibi_luffy,
                                "chibi_zoro" to com.example.downloader.R.drawable.chibi_zoro
                            )),
                            AvatarCategory("Naruto", listOf(
                                "chibi_naruto" to com.example.downloader.R.drawable.chibi_naruto,
                                "chibi_kakashi" to com.example.downloader.R.drawable.chibi_kakashi
                            )),
                            AvatarCategory("Dragon Ball", listOf(
                                "chibi_goku" to com.example.downloader.R.drawable.chibi_goku,
                                "chibi_vegeta" to com.example.downloader.R.drawable.chibi_vegeta
                            )),
                            AvatarCategory("Genshin Impact", listOf(
                                "chibi_paimon" to com.example.downloader.R.drawable.chibi_paimon,
                                "chibi_zhongli" to com.example.downloader.R.drawable.chibi_zhongli
                            )),
                            AvatarCategory("Honkai Star Rail", listOf(
                                "chibi_march7th" to com.example.downloader.R.drawable.chibi_march7th,
                                "chibi_kafka" to com.example.downloader.R.drawable.chibi_kafka
                            )),
                            AvatarCategory("Wuthering Waves", listOf(
                                "chibi_rover_wuwa" to com.example.downloader.R.drawable.chibi_rover_wuwa
                            ))
                        )

                        categories.forEach { category ->
                            Text(
                                category.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                category.items.forEach { (id, resId) ->
                                    val isSelected = mascotAvatar == id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { coroutineScope.launch { appSettings.setMascotAvatar(id) } }
                                    ) {
                                        androidx.compose.foundation.Image(
                                            painter = androidx.compose.ui.res.painterResource(id = resId),
                                            contentDescription = id,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                            )
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(20.dp)
                                            )
                                        }
                                    }
                                }
                                // Fill remaining space if odd number of items
                                if (category.items.size % 2 != 0 && category.items.size < 3) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun DownloadSettings() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val coroutineScope = rememberCoroutineScope()
    val playlistLimit by appSettings.playlistLimitFlow.collectAsState(initial = 25)
    
    var showCustomLimitInline by remember { mutableStateOf(false) }
    var customLimitText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var showLimitDropdown by remember { mutableStateOf(false) }
    val limitOptions = listOf(10, 25, 50, 100)

    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Playlist Fetch Limit", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                            Text("Max videos to fetch", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Box {
                        TextButton(onClick = { showLimitDropdown = true }) { Text("$playlistLimit", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                        DropdownMenu(
                            expanded = showLimitDropdown, onDismissRequest = { showLimitDropdown = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            limitOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text("$option videos", color = if (option == playlistLimit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
                                    onClick = { coroutineScope.launch { appSettings.setPlaylistLimit(option) }; showLimitDropdown = false }
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            DropdownMenuItem(
                                text = { Text("Custom...", color = if (!limitOptions.contains(playlistLimit)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
                                onClick = { showCustomLimitInline = !showCustomLimitInline; showLimitDropdown = false }
                            )
                        }
                    }
                }
                
                if (showCustomLimitInline) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        OutlinedTextField(
                            value = customLimitText,
                            onValueChange = { customLimitText = it },
                            label = { Text("Max Videos") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        if (errorMsg.isNotEmpty()) {
                            Text(errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showCustomLimitInline = false }) {
                                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val limit = customLimitText.toIntOrNull()
                                    if (limit == null || limit <= 0) errorMsg = "Please enter a valid positive number"
                                    else { coroutineScope.launch { appSettings.setPlaylistLimit(limit); showCustomLimitInline = false } }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.background
                                )
                            ) {
                                Text("Save", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

