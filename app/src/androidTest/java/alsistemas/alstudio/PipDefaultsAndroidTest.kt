package alsistemas.alstudio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PipDefaultsAndroidTest {
    @Test fun persistsAcrossStoreInstancesAndHandlesInvalidPreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "pip_defaults_test_" + UUID.randomUUID()
        try {
            val store = PipDefaultsStore(context, name)
            assertEquals(PipDefaults(), store.load())
            val custom = PipDefaults(42, 2, 0, 0)
            assertTrue(store.save(custom))
            assertEquals(custom, PipDefaultsStore(context, name).load())
            assertTrue(context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
                .putString("size_percent", "bad").putInt("column", 999).commit())
            assertEquals(PipDefaults(20, 2, 2, 0), store.load())
            assertTrue(store.save(PipDefaults()))
            assertEquals(PipDefaults(), PipDefaultsStore(context, name).load())
        } finally { context.deleteSharedPreferences(name) }
    }
}
