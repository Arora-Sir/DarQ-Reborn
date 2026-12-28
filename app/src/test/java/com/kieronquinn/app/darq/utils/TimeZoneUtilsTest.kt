package com.kieronquinn.app.darq.utils

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

// NOTE: Sunset to Sunrise mode needs a place for the device time zone, so a missed lookup stops the schedule.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class TimeZoneUtilsTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun place(id: String) = TimeZoneUtils.getLatLngForTimezone(context, TimeZone.getTimeZone(id))

    // NOTE: A checkout on Windows gives zone.tab CRLF line endings, and most lines end right after the zone name.
    @Test
    fun zonesWithoutACommentAreFound() {
        assertNotNull(place("Asia/Kolkata"))
        assertNotNull(place("Europe/London"))
        assertNotNull(place("America/Los_Angeles"))
    }

    // NOTE: A device can report an old zone name, which zone.tab lists under its new name.
    @Test
    fun anOldZoneNameFindsTheSamePlace() {
        assertNotNull(place("Asia/Calcutta"))
        assertEquals(place("Asia/Kolkata"), place("Asia/Calcutta"))
    }

    @Test
    fun aZoneWithoutACountryHasNoPlace() {
        assertNull(place("UTC"))
    }

}
