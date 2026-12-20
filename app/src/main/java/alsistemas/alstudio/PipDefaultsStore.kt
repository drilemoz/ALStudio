package alsistemas.alstudio

import android.content.Context

internal class PipDefaultsStore(context: Context, preferencesName: String = "pip_defaults_v1") {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun load(): PipDefaults {
        val base = PipDefaults()
        fun read(key: String, fallback: Int): Int =
            runCatching { prefs.getInt(key, fallback) }.getOrDefault(fallback)
        return PipDefaults(
            sizePercent = read("size_percent", base.sizePercent),
            row = read("row", base.row),
            column = read("column", base.column),
            marginPercent = read("margin_percent", base.marginPercent),
            logoId = runCatching { prefs.getString("logo_id", null) }.getOrNull(),
            automatic = runCatching { prefs.getBoolean("automatic", false) }.getOrDefault(false),
            opacityPercent = read("opacity_percent", 100)
        ).normalized()
    }

    fun save(defaults: PipDefaults): Boolean {
        val value = defaults.normalized()
        if (value.logoId != null && PrivateOverlayLibrary.entries(appContext).none { it.name == value.logoId }) return false
        return prefs.edit()
            .putInt("size_percent", value.sizePercent)
            .putInt("row", value.row)
            .putInt("column", value.column)
            .putInt("margin_percent", value.marginPercent)
            .putString("logo_id", value.logoId)
            .putBoolean("automatic", value.automatic)
            .putInt("opacity_percent", value.opacityPercent)
            .commit()
    }
}
