package com.kieronquinn.app.darq.components.github

import com.kieronquinn.app.darq.BuildConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

// NOTE: A download that the system killed leaves a partial file under the update name, and the updater once offered any non-empty file for install.
class UpdateCacheTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val darq: (File) -> String? = { BuildConfig.APPLICATION_ID }

    private fun file(size: Int) = folder.newFile().apply { writeBytes(ByteArray(size)) }

    @Test
    fun completeDarqApkIsReused() {
        assertTrue(UpdateChecker.isReusableApk(file(100), 100, darq))
    }

    @Test
    fun shortFileIsDownloadedAgain() {
        assertFalse(UpdateChecker.isReusableApk(file(60), 100, darq))
    }

    @Test
    fun unreadableApkIsDownloadedAgain() {
        assertFalse(UpdateChecker.isReusableApk(file(100), 100) { null })
    }

    @Test
    fun anotherPackageIsDownloadedAgain() {
        assertFalse(UpdateChecker.isReusableApk(file(100), 100) { "com.darq.forcedarkprobe" })
    }

    @Test
    fun unknownSizeStillChecksThePackage() {
        assertTrue(UpdateChecker.isReusableApk(file(100), 0, darq))
        assertFalse(UpdateChecker.isReusableApk(file(100), 0) { null })
    }

    @Test
    fun emptyOrMissingFileIsDownloadedAgain() {
        assertFalse(UpdateChecker.isReusableApk(file(0), 0, darq))
        assertFalse(UpdateChecker.isReusableApk(File(folder.root, "absent.apk"), 100, darq))
    }

}
