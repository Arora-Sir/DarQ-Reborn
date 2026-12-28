package com.kieronquinn.app.darq.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SunTimesTest {

    private fun at(zone: String, month: Int, day: Int, hour: Int = 12) =
        Calendar.getInstance(TimeZone.getTimeZone(zone)).apply {
            clear()
            set(2026, month, day, hour, 0)
        }

    // NOTE: The expected values were recorded with commons-suncalc 2.4, so a library upgrade cannot move the schedule unnoticed.
    @Test
    fun sunTimesMatchTheValuesRecordedBeforeTheUpgrade() {
        fun check(times: Pair<Long?, Long?>, rise: Long, set: Long) {
            assertEquals(rise.toDouble(), times.first!!.toDouble(), 120_000.0)
            assertEquals(set.toDouble(), times.second!!.toDouble(), 120_000.0)
        }
        check(AutoDarkUtils.sunTimes(28.61, 77.21, at("Asia/Kolkata", Calendar.JUNE, 21)), 1782086040000, 1782049920000)
        check(AutoDarkUtils.sunTimes(51.51, -0.13, at("Europe/London", Calendar.DECEMBER, 21)), 1797926640000, 1797868440000)
        check(AutoDarkUtils.sunTimes(-33.87, 151.21, at("Australia/Sydney", Calendar.MARCH, 20)), 1774036740000, 1773994020000)
    }

    // NOTE: Expect the next event weeks ahead inside the polar circle, where the sun neither rises nor sets for a while.
    // NOTE: Polar night in Tromso ends in mid January.
    @Test
    fun polarNightStaysDarkAndPolarDayStaysLight() {
        fun tromso(month: Int) = AutoDarkUtils.sunTimes(69.65, 18.96, at("Europe/Oslo", month, 21))
        val (nightRise, nightSet) = tromso(Calendar.DECEMBER)
        assertTrue(AutoDarkUtils.isSunScheduleDark(nightRise!!, nightSet!!))
        assertTrue(nightRise in at("Europe/Oslo", Calendar.DECEMBER, 31 + 12).timeInMillis..at("Europe/Oslo", Calendar.DECEMBER, 31 + 18).timeInMillis)
        val (dayRise, daySet) = tromso(Calendar.JUNE)
        assertFalse(AutoDarkUtils.isSunScheduleDark(dayRise!!, daySet!!))
    }

    @Test
    fun sunsetModeIsDarkOnlyAtNight() {
        fun darkAt(hour: Int): Boolean {
            val (rise, set) = AutoDarkUtils.sunTimes(28.61, 77.21, at("Asia/Kolkata", Calendar.JUNE, 21, hour))
            return AutoDarkUtils.isSunScheduleDark(rise!!, set!!)
        }
        assertEquals(listOf(true, false, false, true), listOf(3, 9, 15, 22).map(::darkAt))
    }
}
