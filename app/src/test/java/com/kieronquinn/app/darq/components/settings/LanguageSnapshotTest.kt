package com.kieronquinn.app.darq.components.settings

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// NOTE: A restored snapshot sets the language it holds, so a snapshot older than the last language change would bring the old language back.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class LanguageSnapshotTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun snapshotLanguageAfter(timeoutMillis: Long, expected: String): String? {
        val snapshot = SettingsSnapshot(context.filesDir)
        val deadline = System.currentTimeMillis() + timeoutMillis
        while (System.currentTimeMillis() < deadline && snapshot.read()?.settings?.language != expected) Thread.sleep(20)
        return snapshot.read()?.settings?.language
    }

    @Test
    fun aLanguageChangeIsWrittenToTheSnapshot() {
        AppSharedPreferences(context).languageTag = "hi"
        assertEquals("hi", snapshotLanguageAfter(5_000, "hi"))
    }

}
