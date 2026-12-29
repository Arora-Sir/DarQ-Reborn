package com.kieronquinn.app.darq.ui.screens.settings.apppicker

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import com.kieronquinn.app.darq.R
import com.kieronquinn.app.darq.components.apps.InstalledAppsRepository
import com.kieronquinn.app.darq.components.settings.AppSharedPreferences
import com.kieronquinn.app.darq.model.settings.AppPickerItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

// NOTE: A ticked app stays where it is until the picker opens again, so its row does not jump away under the finger.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class AppPickerSectionsTest {

    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @Test
    fun aTickedAppStaysInItsSectionUntilThePickerOpensAgain() = runBlocking {
        install("com.example.alpha", "Alpha")
        install("com.example.beta", "Beta")
        val repository = InstalledAppsRepository(app)
        repository.refreshNow()
        val settings = AppSharedPreferences(app)
        settings.enabledApps = arrayOf("com.example.alpha")
        val opened = listOf("active", "com.example.alpha", "all", "com.example.beta")

        val picker = SettingsAppPickerViewModelImpl(repository, settings)
        assertEquals(opened, rows(picker.loadState.value))

        val beta = apps(picker.loadState.value).first { it.packageName == "com.example.beta" }
        picker.onPackageEnabledChanged(beta.copy(enabled = true))
        val ticked = withTimeout(5000) {
            picker.loadState.first { state -> apps(state).any { it.packageName == "com.example.beta" && it.enabled } }
        }
        assertEquals(opened, rows(ticked))

        val reopened = SettingsAppPickerViewModelImpl(repository, settings)
        assertEquals(listOf("active", "com.example.alpha", "com.example.beta"), rows(reopened.loadState.value))
    }

    private fun items(state: SettingsAppPickerViewModel.LoadState) = (state as SettingsAppPickerViewModel.LoadState.Loaded).apps

    private fun apps(state: SettingsAppPickerViewModel.LoadState) = items(state).filterIsInstance<AppPickerItem.App>()

    private fun rows(state: SettingsAppPickerViewModel.LoadState) = items(state).mapNotNull {
        when (it) {
            is AppPickerItem.Header -> if (it.titleResId == R.string.app_picker_header_active) "active" else "all"
            is AppPickerItem.App -> it.packageName
            else -> null
        }
    }

    private fun install(packageName: String, label: String) {
        val shadowPm = shadowOf(app.packageManager)
        val appInfo = ApplicationInfo().apply {
            this.packageName = packageName
            this.nonLocalizedLabel = label
        }
        shadowPm.installPackage(PackageInfo().apply {
            this.packageName = packageName
            this.applicationInfo = appInfo
        })
        shadowPm.addResolveInfoForIntent(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                this.name = "$packageName.MainActivity"
                this.applicationInfo = appInfo
            }
        })
    }

}
