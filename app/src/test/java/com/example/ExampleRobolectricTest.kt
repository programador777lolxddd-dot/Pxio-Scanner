package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PXIO Scanner", appName)
  }

  @Test
  fun `spanish and english navigation labels load properly`() {
    val base = ApplicationProvider.getApplicationContext<Context>()

    val enConfig = Configuration(base.resources.configuration).apply { setLocale(Locale.ENGLISH) }
    val enContext = base.createConfigurationContext(enConfig)
    assertEquals("Camera", enContext.getString(R.string.nav_camera))
    assertEquals("Scanner", enContext.getString(R.string.nav_scanner))
    assertEquals("History", enContext.getString(R.string.nav_history))
    assertEquals("Settings", enContext.getString(R.string.nav_settings))

    val esConfig =
      Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag("es")) }
    val esContext = base.createConfigurationContext(esConfig)
    assertEquals("Cámara", esContext.getString(R.string.nav_camera))
    assertEquals("Escáner", esContext.getString(R.string.nav_scanner))
    assertEquals("Historial", esContext.getString(R.string.nav_history))
    assertEquals("Ajustes", esContext.getString(R.string.nav_settings))
  }
}
