package alsistemas.alstudio

import android.content.Context

internal class PipDefaultsStore(context: Context, preferencesName: String = "pip_defaults_v1") {
    private val prefs = context.applicationContext.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun load(): PipDefaults {
        val base = PipDefaults()
        fun read(key: String, fallback: Int): Int =
            runCatching { prefs.getInt(key, fallback) }.getOrDefault(fallback)
        return PipDefaults(
            sizePercent = read("size_percent", base.sizePercent),
            row = read("row", base.row),
            column = read("column", base.column),
            marginPercent = read("margin_percent", base.marginPercent)
        ).normalized()
    }

    fun save(defaults: PipDefaults): Boolean {
        val value = defaults.normalized()
        return prefs.edit()
            .putInt("size_percent", value.sizePercent)
            .putInt("row", value.row)
            .putInt("column", value.column)
            .putInt("margin_percent", value.marginPercent)
            .commit()
    }
}
