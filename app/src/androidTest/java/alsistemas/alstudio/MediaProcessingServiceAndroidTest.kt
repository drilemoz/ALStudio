package alsistemas.alstudio

import android.os.Handler
import android.os.Looper
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Teste real de promoção, minimização e conclusão, sem exigir codec ou rede. */
@RunWith(AndroidJUnit4::class)
class MediaProcessingServiceAndroidTest {
    @Test fun startedTaskCanFinishWhileActivityIsMinimized() {
        val ready = CountDownLatch(1)
        val finished = CountDownLatch(1)
        val minimized = AtomicBoolean(false)
        val error = AtomicReference<String?>(null)
        val ticketRef = AtomicReference<MediaProcessingService.Ticket?>(null)
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            scenario.onActivity { activity ->
                val ticket = MediaProcessingService.begin(activity, "Teste de processamento",
                    interrupted = { reason -> error.set(reason); ready.countDown(); finished.countDown() })
                ticketRef.set(ticket)
                ticket.whenReady {
                    ticket.phase("Processando")
                    minimized.set(activity.moveTaskToBack(true))
                    ready.countDown()
                    Handler(Looper.getMainLooper()).postDelayed({
                        ticket.finish(true)
                        finished.countDown()
                    }, 1500L)
                }
            }
            assertTrue("O serviço não foi promovido.", ready.await(15, TimeUnit.SECONDS))
            assertTrue("A tarefa Android não foi minimizada.", minimized.get())
            assertTrue("A operação não terminou em segundo plano.", finished.await(15, TimeUnit.SECONDS))
            assertNull(error.get())
        } finally {
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync {
                ticketRef.get()?.finish()
            }
            scenario.close()
        }
    }
}
