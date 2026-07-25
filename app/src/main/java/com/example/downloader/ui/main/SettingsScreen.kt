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
import kotlinx.coroutines.launch

enum class SettingsPage { Main, Security, Network, Appearance, Downloads }

@Composable
fun SettingsTab(onOpenDrawer: () -> Unit = {}) {
    var currentPage by remember { mutableStateOf(SettingsPage.Main) }
    
    BackHandler(enabled = currentPage != SettingsPage.Main) {
        currentPage = SettingsPage.Main
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(modifier = Modifier.fillMaxWidth(), color = DarkSurfaceContainer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage == SettingsPage.Main) {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.padding(end = 8.dp)) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = DarkOnSurface)
                    }
                } else {
                    IconButton(onClick = { currentPage = SettingsPage.Main }, modifier = Modifier.padding(end = 8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkOnSurface)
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
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurface
                    )
                    if (currentPage == SettingsPage.Main) {
                        Text("App preferences and security", fontSize = 12.sp, color = DarkOnSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }

        HorizontalDivider(color = DarkOutlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)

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
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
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
                    Text(title, fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                    Text(subtitle, fontSize = 12.sp, color = DarkOnSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = DarkOnSurfaceVariant)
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
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isAppLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen, contentDescription = null, tint = if (isAppLockEnabled) MaterialTheme.colorScheme.primary else DarkOnSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("App Lock", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                            Text("Require password to open app", fontSize = 12.sp, color = DarkOnSurfaceVariant)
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
                        colors = SwitchDefaults.colors(checkedThumbColor = DarkSurface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = DarkOnSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }

                if (isAppLockEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showUpdatePasswordInline = !showUpdatePasswordInline }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (showUpdatePasswordInline) DarkOnSurfaceVariant else MaterialTheme.colorScheme.primary),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = Brush.linearGradient(listOf(if (showUpdatePasswordInline) DarkOutlineVariant else MaterialTheme.colorScheme.primary, if (showUpdatePasswordInline) DarkOutlineVariant else MaterialTheme.colorScheme.secondary)))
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
                                    unfocusedBorderColor = DarkOutlineVariant,
                                    cursorColor = MaterialTheme.colorScheme.primary,
                                    focusedTextColor = DarkOnSurface,
                                    unfocusedTextColor = DarkOnSurface,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = DarkOnSurfaceVariant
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
                                    unfocusedBorderColor = DarkOutlineVariant,
                                    cursorColor = MaterialTheme.colorScheme.primary,
                                    focusedTextColor = DarkOnSurface,
                                    unfocusedTextColor = DarkOnSurface,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = DarkOnSurfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (updateErrorMsg.isNotEmpty()) {
                                Text(updateErrorMsg, color = DarkError, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = { showUpdatePasswordInline = false }
                                ) {
                                    Text("Cancel", color = DarkOnSurfaceVariant)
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
                                        contentColor = DarkBackground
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
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = DarkOnSurfaceVariant, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Biometric Unlock", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                                Text("Use fingerprint or face", fontSize = 12.sp, color = DarkOnSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { checked -> coroutineScope.launch { appSettings.setBiometricEnabled(checked) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = DarkSurface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = DarkOnSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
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
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, contentDescription = null, tint = DarkOnSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Wi-Fi Only", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                            Text("Pause downloads on cellular data", fontSize = 12.sp, color = DarkOnSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isWifiOnly,
                        onCheckedChange = { checked -> coroutineScope.launch { appSettings.setWifiOnly(checked) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = DarkSurface, checkedTrackColor = MaterialTheme.colorScheme.primary, uncheckedThumbColor = DarkOnSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant)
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
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Dark Theme (OLED)", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                            Text("Neon velocity dark aesthetic", fontSize = 12.sp, color = DarkOnSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = true,
                        onCheckedChange = { },
                        enabled = false,
                        colors = SwitchDefaults.colors(
                            disabledCheckedThumbColor = DarkSurface,
                            disabledCheckedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Color Accent Picker Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Accent Color", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                        Text("Choose your preferred neon highlight color", fontSize = 12.sp, color = DarkOnSurfaceVariant)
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
                                        color = if (isSelected) DarkOnSurface else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = DarkBackground,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else DarkOnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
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
            shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = DarkOnSurfaceVariant, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Playlist Fetch Limit", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                            Text("Max videos to fetch", fontSize = 12.sp, color = DarkOnSurfaceVariant)
                        }
                    }
                    Box {
                        TextButton(onClick = { showLimitDropdown = true }) { Text("$playlistLimit", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                        DropdownMenu(
                            expanded = showLimitDropdown, onDismissRequest = { showLimitDropdown = false },
                            modifier = Modifier.background(DarkSurfaceContainerHigh)
                        ) {
                            limitOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text("$option videos", color = if (option == playlistLimit) MaterialTheme.colorScheme.primary else DarkOnSurface) },
                                    onClick = { coroutineScope.launch { appSettings.setPlaylistLimit(option) }; showLimitDropdown = false }
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = DarkOutlineVariant.copy(alpha = 0.5f))
                            DropdownMenuItem(
                                text = { Text("Custom...", color = if (!limitOptions.contains(playlistLimit)) MaterialTheme.colorScheme.primary else DarkOnSurface) },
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
                                unfocusedBorderColor = DarkOutlineVariant,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedTextColor = DarkOnSurface,
                                unfocusedTextColor = DarkOnSurface,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = DarkOnSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorMsg.isNotEmpty()) {
                            Text(errorMsg, color = DarkError, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showCustomLimitInline = false }) {
                                Text("Cancel", color = DarkOnSurfaceVariant)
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
                                    contentColor = DarkBackground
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
