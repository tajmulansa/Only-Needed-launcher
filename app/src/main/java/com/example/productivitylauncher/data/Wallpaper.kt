package com.example.productivitylauncher.data

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.core.graphics.ColorUtils

/**
 * True when dark text reads well on the phone's wallpaper, false when light text does, null when Android cannot say
 * (before Android 8.1, or some live wallpapers). Needs no permission: it reads only the wallpaper's main colours.
 */
fun wallpaperSupportsDarkText(context: Context): Boolean? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
    return runCatching {
        val colors = WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        when {
            colors == null -> null
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
            else -> ColorUtils.calculateLuminance(colors.primaryColor.toArgb()) > 0.6
        }
    }.getOrNull()
}
