package com.example.downloader

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data class PlayerNav(val path: String, val name: String) : NavKey
@Serializable data class MusicPlayerNav(val path: String, val name: String) : NavKey
