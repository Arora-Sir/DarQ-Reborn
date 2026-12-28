package com.kieronquinn.app.darq.components.settings

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kieronquinn.app.darq.model.settings.SettingsBackup
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// NOTE: Each test restores one group over different settings and expects only that group to change.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class RestoreGroupsTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private val backup = SettingsBackup(
        enabled = true,
        autoDarkTheme = false,
        useLocation = false,
        sendAppCloses = false,
        oxygenForceDark = false,
        alwaysForceDark = true,
        developerOptions = false,
        monetColor = 0x112233,
        xposedAggressiveDark = false,
        xposedInvertStatus = false,
        enabledApps = listOf("com.example.restored"),
        themePureBlack = true,
        themeAccent = "teal",
        language = "hi"
    )

    private data class Result(val apps: List<String>, val accent: String, val pureBlack: Boolean, val language: String?, val alwaysDark: Boolean)

    private val kept = Result(listOf("com.example.kept"), "green", false, "uk", false)
    private val restored = Result(listOf("com.example.restored"), "teal", true, "hi", true)

    private fun restore(groups: Set<RestoreGroup>): Result {
        val settings = AppSharedPreferences(context)
        settings.enabledApps = kept.apps.toTypedArray()
        settings.themeAccent = kept.accent
        settings.themePureBlack = kept.pureBlack
        settings.languageTag = kept.language
        settings.alwaysForceDark = kept.alwaysDark
        runBlocking { settings.fromSettingsBackup(backup, groups) }
        return Result(settings.enabledApps.toList(), settings.themeAccent, settings.themePureBlack, settings.languageTag, settings.alwaysForceDark)
    }

    @Test
    fun appsOnly() {
        assertEquals(kept.copy(apps = restored.apps), restore(setOf(RestoreGroup.APPS)))
    }

    @Test
    fun appearanceOnly() {
        assertEquals(kept.copy(accent = restored.accent, pureBlack = restored.pureBlack), restore(setOf(RestoreGroup.APPEARANCE)))
    }

    @Test
    fun languageOnly() {
        assertEquals(kept.copy(language = restored.language), restore(setOf(RestoreGroup.LANGUAGE)))
    }

    @Test
    fun otherSettingsOnly() {
        assertEquals(kept.copy(alwaysDark = restored.alwaysDark), restore(setOf(RestoreGroup.OTHER)))
    }

    @Test
    fun everyGroupEqualsAFullRestore() {
        assertEquals(restored, restore(RestoreGroup.values().toSet()))
    }

}
