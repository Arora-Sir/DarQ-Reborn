package com.kieronquinn.app.darq.components.apps

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class InstalledAppsRepositoryTest {

    private lateinit var app: Application
    private lateinit var cacheFile: File
    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        cacheFile = File(app.filesDir, "app_list_cache.json")
        cacheFile.delete()
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
        Settings.Global.putInt(app.contentResolver, Settings.Global.BOOT_COUNT, 7)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
        cacheFile.delete()
    }

    @Test
    fun emptyScanBeforePermissionGrantRecoversWhenAppsBecomeVisible() = runBlocking {
        val repository = InstalledAppsRepository(app)

        // First scan happens before an OEM app list permission is granted, so only DarQ (filtered out) is visible.
        repository.refreshNow()

        assertEquals(emptyList<InstalledAppsRepository.App>(), repository.apps.value)
        assertFalse(cacheFile.exists())

        // Simulate granting app list access without any package sequence change.
        installLaunchableApp("com.example.demo", "Demo")
        repository.refreshNow()

        assertEquals(listOf("com.example.demo"), repository.apps.value?.map { it.packageName })
        assertTrue(cacheFile.exists())
        val cachedApps = JSONObject(cacheFile.readText(Charsets.UTF_8)).getJSONArray("apps")
        assertEquals(1, cachedApps.length())
    }

    @Test
    fun existingEmptyCacheFromPreviousVersionIsIgnoredAndRebuilt() = runBlocking {
        // Matches the broken app_list_cache.json written before granting Samsung GET_APP_LIST on v3.2.0.
        val emptyCache = JSONObject()
            .put("version", 1)
            .put("sequence", 0)
            .put("boot", 7)
            .put("locale", Locale.US.toLanguageTag())
            .put("apps", JSONArray())
        cacheFile.writeText(emptyCache.toString(), Charsets.UTF_8)
        installLaunchableApp("com.example.recovered", "Recovered")

        val repository = InstalledAppsRepository(app)
        repository.refreshNow()

        assertEquals(listOf("com.example.recovered"), repository.apps.value?.map { it.packageName })
        val cachedApps = JSONObject(cacheFile.readText(Charsets.UTF_8)).getJSONArray("apps")
        assertEquals(1, cachedApps.length())
    }

    @Test
    fun emptyInMemoryCacheTriggersFullScanInsteadOfPartialIncrementalUpdate() = runBlocking {
        val repository = InstalledAppsRepository(app)
        repository.refreshNow()
        assertEquals(emptyList<InstalledAppsRepository.App>(), repository.apps.value)

        // Both apps become visible on grant, and only one appears in getChangedPackages.
        installLaunchableApp("com.example.existing", "Existing")
        installLaunchableApp("com.example.changed", "Changed")
        shadowOf(app.packageManager).addChangedPackage(0, "com.example.changed")

        repository.refreshNow()

        assertEquals(
            listOf("com.example.changed", "com.example.existing"),
            repository.apps.value?.map { it.packageName }
        )
    }

    @Test
    fun populatedCacheRemainsAvailableAcrossRestartWithoutPackageChanges() = runBlocking {
        installLaunchableApp("com.example.one", "One")
        val firstRepo = InstalledAppsRepository(app)
        firstRepo.refreshNow()
        assertEquals(listOf("com.example.one"), firstRepo.apps.value?.map { it.packageName })
        assertTrue(cacheFile.exists())

        // A new label without a change record shows whether the cached entry is reused or loaded again.
        installLaunchableApp("com.example.one", "Renamed")

        val secondRepo = InstalledAppsRepository(app)
        secondRepo.refreshNow()
        assertEquals(listOf("One"), secondRepo.apps.value?.map { it.label })
    }

    @Test
    fun partialCacheFromPreviousVersionIsCompletedOnRefresh() = runBlocking {
        // NOTE: Version 3.2.0 saved only the apps that changed after an empty first scan, so its cache can be incomplete without being empty.
        val partialCache = JSONObject()
            .put("version", 1)
            .put("sequence", 0)
            .put("boot", 7)
            .put("locale", Locale.US.toLanguageTag())
            .put("apps", JSONArray().put(JSONObject().put("p", "com.example.updated").put("l", "Updated").put("x", true)))
        cacheFile.writeText(partialCache.toString(), Charsets.UTF_8)
        installLaunchableApp("com.example.updated", "Updated")
        installLaunchableApp("com.example.missing", "Missing")

        val repository = InstalledAppsRepository(app)
        repository.refreshNow()

        assertEquals(listOf("com.example.missing", "com.example.updated"), repository.apps.value?.map { it.packageName })
        assertEquals(2, JSONObject(cacheFile.readText(Charsets.UTF_8)).getJSONArray("apps").length())
    }

    @Test
    fun appsThatBecomeVisibleWithoutPackageChangeAreAdded() = runBlocking {
        // NOTE: Some ROMs show only system apps until app list access is granted, so the first list is partial.
        installLaunchableApp("com.example.system", "System")
        val repository = InstalledAppsRepository(app)
        repository.refreshNow()

        installLaunchableApp("com.example.user", "User")
        repository.refreshNow()

        assertEquals(listOf("com.example.system", "com.example.user"), repository.apps.value?.map { it.packageName })
    }

    @Test
    fun appsThatStopBeingVisibleAreDropped() = runBlocking {
        installLaunchableApp("com.example.kept", "Kept")
        installLaunchableApp("com.example.gone", "Gone")
        val repository = InstalledAppsRepository(app)
        repository.refreshNow()

        shadowOf(app.packageManager).removePackage("com.example.gone")
        repository.refreshNow()

        assertEquals(listOf("com.example.kept"), repository.apps.value?.map { it.packageName })
    }

    private fun installLaunchableApp(packageName: String, label: String) {
        val shadowPm = shadowOf(app.packageManager)
        val appInfo = ApplicationInfo().apply {
            this.packageName = packageName
            this.nonLocalizedLabel = label
        }
        val pkgInfo = PackageInfo().apply {
            this.packageName = packageName
            this.applicationInfo = appInfo
        }
        shadowPm.installPackage(pkgInfo)
        val resolveInfo = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                this.name = "$packageName.MainActivity"
                this.applicationInfo = appInfo
            }
        }
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        shadowPm.addResolveInfoForIntent(launchIntent, resolveInfo)
    }

}
