package com.oneui.iconpack.data

import android.content.Context
import org.json.JSONObject

class PrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("oneui_iconpack_prefs", Context.MODE_PRIVATE)

    fun loadGlobalConfig(): GlobalStyleConfig {
        val presetId = prefs.getString("preset", IconThemePreset.ONE_UI_95.id)
        val preset = IconThemePreset.values().firstOrNull { it.id == presetId }
            ?: IconThemePreset.ONE_UI_95
        return GlobalStyleConfig(
            preset = preset,
            squirclePower = prefs.getFloat("squirclePower", 4.6f),
            globalScale = prefs.getFloat("globalScale", 0.82f),
            showGlossHighlight = prefs.getBoolean("showGloss", true),
            darkMode = prefs.getBoolean("darkMode", false),
            monoAccentArgb = prefs.getLong("monoAccent", 0xFF3B82F6L)
        )
    }

    fun saveGlobalConfig(config: GlobalStyleConfig) {
        prefs.edit()
            .putString("preset", config.preset.id)
            .putFloat("squirclePower", config.squirclePower)
            .putFloat("globalScale", config.globalScale)
            .putBoolean("showGloss", config.showGlossHighlight)
            .putBoolean("darkMode", config.darkMode)
            .putLong("monoAccent", config.monoAccentArgb)
            .apply()
    }

    fun loadOverrides(): Map<String, AppOverride> {
        val raw = prefs.getString("overrides_json", "{}") ?: "{}"
        val result = mutableMapOf<String, AppOverride>()
        try {
            val root = JSONObject(raw)
            val keys = root.keys()
            while (keys.hasNext()) {
                val pkg = keys.next()
                val obj = root.getJSONObject(pkg)
                val modeId = obj.optString("mode", IconMode.AUTO.id)
                val mode = IconMode.values().firstOrNull { it.id == modeId } ?: IconMode.AUTO
                val glyph = if (obj.has("glyph") && !obj.isNull("glyph")) obj.getString("glyph") else null
                val color = if (obj.has("color") && !obj.isNull("color")) obj.getLong("color") else null
                val scale = obj.optDouble("scale", 0.80).toFloat()
                result[pkg] = AppOverride(pkg, mode, glyph, color, scale)
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveOverrides(overrides: Map<String, AppOverride>) {
        val root = JSONObject()
        overrides.forEach { (pkg, ov) ->
            val obj = JSONObject()
            obj.put("mode", ov.mode.id)
            if (ov.glyphId != null) obj.put("glyph", ov.glyphId)
            if (ov.bgColorArgb != null) obj.put("color", ov.bgColorArgb)
            obj.put("scale", ov.iconScale.toDouble())
            root.put(pkg, obj)
        }
        prefs.edit().putString("overrides_json", root.toString()).apply()
    }
}
