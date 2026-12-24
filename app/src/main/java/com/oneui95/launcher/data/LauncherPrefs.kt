package com.oneui95.launcher.data

import android.content.Context

class LauncherPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("oneui95_launcher_prefs", Context.MODE_PRIVATE)

    fun getHomePackages(): List<String> {
        val raw = prefs.getString("home_pkgs", "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
    }

    fun setHomePackages(pkgs: List<String>) {
        prefs.edit().putString("home_pkgs", pkgs.distinct().joinToString(",")).apply()
    }

    fun getDockPackages(): List<String> {
        val raw = prefs.getString("dock_pkgs", "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
    }

    fun setDockPackages(pkgs: List<String>) {
        prefs.edit().putString("dock_pkgs", pkgs.distinct().take(4).joinToString(",")).apply()
    }
}
