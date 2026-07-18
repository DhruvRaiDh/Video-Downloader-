package com.example.downloader.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.History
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.downloader.data.AppSettings
import com.example.downloader.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsTab() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val coroutineScope = rememberCoroutineScope()
    
    val isAppLockEnabled by appSettings.isAppLockEnabledFlow.collectAsState(initial = false)
    val appLockPassword by appSettings.appLockPasswordFlow.collectAsState(initial = null)
    val isBiometricEnabled by appSettings.isBiometricEnabledFlow.collectAsState(initial = false)
    val isWifiOnly by appSettings.isWifiOnlyFlow.collectAsState(initial = false)

    var showSetPasswordDialog by remember { mutableStateOf(false) }
    var showUpdatePasswordDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    if (showHistoryDialog) {
        val historyItems = remember { mutableStateOf<List<com.example.downloader.data.HistoryItem>>(emptyList()) }
        LaunchedEffect(Unit) {
            historyItems.value = com.example.downloader.data.DownloadHistoryHelper.getHistory(context)
        }
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Download History") },
            text = {
                if (historyItems.value.isEmpty()) {
                    Text("No history found.", color = DarkOnSurfaceVariant)
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(historyItems.value.size) { index ->
                            val item = historyItems.value[index]
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(item.title, color = DarkOnSurface, fontSize = 14.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(item.timestamp))
                                Text("$dateStr • ${if (item.isAudio) "Audio" else "Video"}", color = DarkOnSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) { Text("Close", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { 
                    coroutineScope.launch { 
                        com.example.downloader.data.DownloadHistoryHelper.clearHistory(context)
                        showHistoryDialog = false 
                    }
                }) { Text("Clear History", color = DarkError) }
            },
            containerColor = DarkSurfaceContainerHigh,
            titleContentColor = DarkOnSurface
        )
    }

    if (showSetPasswordDialog) {
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSetPasswordDialog = false },
            title = { Text("Set App Lock Password") },
            text = {
                Column {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkOnSurface,
                            unfocusedTextColor = DarkOnSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkOnSurface,
                            unfocusedTextColor = DarkOnSurface
                        )
                    )
                    if (errorMsg.isNotEmpty()) {
                        Text(errorMsg, color = DarkError, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (password.isEmpty()) {
                        errorMsg = "Password cannot be empty"
                    } else if (password != confirmPassword) {
                        errorMsg = "Passwords do not match"
                    } else {
                        coroutineScope.launch {
                            appSettings.setAppLockPassword(password)
                            appSettings.setAppLockEnabled(true)
                            showSetPasswordDialog = false
                        }
                    }
                }) { Text("Save", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showSetPasswordDialog = false }) { Text("Cancel", color = DarkOnSurface) }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = DarkOnSurface
        )
    }

    if (showUpdatePasswordDialog) {
        var oldPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showUpdatePasswordDialog = false },
            title = { Text("Update Password") },
            text = {
                Column {
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Old Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkOnSurface,
                            unfocusedTextColor = DarkOnSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkOnSurface,
                            unfocusedTextColor = DarkOnSurface
                        )
                    )
                    if (errorMsg.isNotEmpty()) {
                        Text(errorMsg, color = DarkError, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (oldPassword != appLockPassword) {
                        errorMsg = "Incorrect old password"
                    } else if (newPassword.isEmpty()) {
                        errorMsg = "New password cannot be empty"
                    } else {
                        coroutineScope.launch {
                            appSettings.setAppLockPassword(newPassword)
                            showUpdatePasswordDialog = false
                        }
                    }
                }) { Text("Update", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showUpdatePasswordDialog = false }) { Text("Cancel", color = DarkOnSurface) }
            },
            containerColor = DarkSurfaceContainerHigh,
            titleContentColor = DarkOnSurface
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(modifier = Modifier.fillMaxWidth(), color = DarkSurfaceContainer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurface)
                    Text("App preferences and security", fontSize = 12.sp, color = DarkOnSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }

        HorizontalDivider(color = DarkOutlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)

        Column(modifier = Modifier.padding(20.dp)) {
            Text("SECURITY", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 12.dp))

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
                            Icon(
                                if (isAppLockEnabled) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (isAppLockEnabled) MaterialTheme.colorScheme.primary else DarkOnSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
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
                                    if (appLockPassword.isNullOrEmpty()) {
                                        showSetPasswordDialog = true
                                    } else {
                                        coroutineScope.launch { appSettings.setAppLockEnabled(true) }
                                    }
                                } else {
                                    coroutineScope.launch { appSettings.setAppLockEnabled(false) }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkSurface,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = DarkOnSurfaceVariant,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }

                    if (isAppLockEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { showUpdatePasswordDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                        ) {
                            Text("Update Password")
                        }
                    }

                    if (isAppLockEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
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
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DarkSurface, checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    uncheckedThumbColor = DarkOnSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("NETWORK & DATA", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 12.dp))

            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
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
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkSurface, checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = DarkOnSurfaceVariant, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkOnSurface),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = Brush.linearGradient(listOf(DarkOutlineVariant, DarkOutlineVariant)))
                    ) {
                        Icon(Icons.Default.History, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Download History")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("APPEARANCE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 12.dp))

            val themeColor by appSettings.themeColorFlow.collectAsState(initial = "Cyan")
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("App Theme Color", fontSize = 16.sp, color = DarkOnSurface, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        listOf(
                            "Cyan" to Color(0xFF4CD7F6),
                            "Orange" to Color(0xFFFF6D00),
                            "Purple" to Color(0xFFD500F9),
                            "Green" to Color(0xFF00E676)
                        ).forEach { (name, color) ->
                            val isSelected = themeColor == name
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) DarkOnSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        coroutineScope.launch { appSettings.setThemeColor(name) }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
