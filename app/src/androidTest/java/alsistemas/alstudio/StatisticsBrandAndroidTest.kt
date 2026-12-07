package alsistemas.alstudio

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StatisticsBrandAndroidTest {
    @Test fun legacyMigrationAndBrandIsolation() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val file = "stats_test_${UUID.randomUUID()}"
        val prefs = base.getSharedPreferences(file, Context.MODE_PRIVATE)
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = prefs
        }
        try {
            assertTrue(prefs.edit().putString("snapshots", """[{"platform":"YOUTUBE","recordedAt":100,"audience":123,"views":456}]""").commit())
            val store = StatisticsStore(context)
            assertEquals(StatsBrand.LEGACY_ID, store.load().single().brandId)
            store.saveBrand(StatsBrand.LEGACY_ID, "Uai")
            val other = store.saveBrand(null, "Cicloviagem").last()
            store.saveProfile(StatsBrand.LEGACY_ID, StatsProfile(StatsPlatform.YOUTUBE, "Uai", "https://youtube.com/@uai"))
            assertTrue(runCatching { store.saveProfile(StatsBrand.LEGACY_ID, StatsProfile(StatsPlatform.YOUTUBE, "Outra", "https://youtube.com/@outra")) }.isFailure)
            store.append(StatsSnapshot(StatsPlatform.YOUTUBE, 200, 20, 30, other.id))
            val restored = StatisticsStore(context)
            assertEquals(123L, restored.load().single { it.brandId == StatsBrand.LEGACY_ID }.audience!!)
            assertEquals(20L, restored.load().single { it.brandId == other.id }.audience!!)
            assertEquals("Uai", restored.loadBrands().first().name)
            assertTrue(runCatching { store.saveProfile(other.id, StatsProfile(StatsPlatform.YOUTUBE, "Duplicado", "https://youtube.com/@uai")) }.isFailure)
        } finally { base.deleteSharedPreferences(file) }
    }
}
