package com.novanex.novaui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NovaUiRobolectricTest {

    @Test
    fun `app name matches NOVA UI branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("NOVA UI", context.getString(R.string.app_name))
        assertEquals("Powered by NOVANEX", context.getString(R.string.brand_developer))
        assertEquals("Beyond the Ordinary.", context.getString(R.string.brand_tagline))
    }

    @Test
    fun `main activity starts without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        controller.pause().stop().destroy()
    }
}
