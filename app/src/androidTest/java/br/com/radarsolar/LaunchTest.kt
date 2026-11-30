package br.com.radarsolar

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Verifica que o app abre no dispositivo sem falha durante a criação da Activity. */
@RunWith(AndroidJUnit4::class)
class LaunchTest {
    @Test fun mainActivityOpens() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
            scenario.onActivity { activity ->
                assertEquals("br.com.radarsolar", activity.packageName)
            }
        }
    }
}
