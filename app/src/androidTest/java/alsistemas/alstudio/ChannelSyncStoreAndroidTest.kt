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
class ChannelSyncStoreAndroidTest {
    @Test fun isolatedSettingsAndAttempts() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val file = "channel_sync_test_${UUID.randomUUID()}"
        val prefs = base.getSharedPreferences(file, Context.MODE_PRIVATE)
        val context = object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = prefs
        }
        try {
            val store = ChannelSyncStore(context)
            val a = ChannelSyncTarget("brand1", "UC" + "a".repeat(22))
            val b = ChannelSyncTarget("brand2", a.channel)
            val c = ChannelSyncTarget(a.brand, "UC" + "b".repeat(22))
            assertEquals(ChannelSyncSettings(), store.settings(a))
            assertTrue(store.save(a, ChannelSyncSettings(15, true), false))
            assertEquals(ChannelSyncSettings(15, true), store.settings(a))
            assertEquals(ChannelSyncSettings(), store.settings(b))
            assertEquals(ChannelSyncSettings(), store.settings(c))
            assertNull(store.background())
            store.mark(a, 12345L)
            store.markFailure(a)
            assertEquals(12345L, store.attempt(a)!!)
            assertTrue(store.failed(a))
            assertNull(store.attempt(b))
            assertFalse(store.failed(b))
            assertTrue(store.save(a, ChannelSyncSettings(0, true), false))
            assertEquals(2L, store.revision(a))
            assertNull(store.background())
        } finally { base.deleteSharedPreferences(file) }
    }
}
