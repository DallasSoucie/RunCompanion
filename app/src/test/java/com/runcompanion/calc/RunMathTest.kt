package com.runcompanion.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RunMathTest {
    private val eps = 1e-9

    // --- parsing ---
    @Test fun parsePace_minSec() = assertEquals(300.0, RunMath.parsePace("5:00")!!, eps)
    @Test fun parsePace_minutesOnly() = assertEquals(300.0, RunMath.parsePace("5")!!, eps)
    @Test fun parsePace_trims() = assertEquals(327.0, RunMath.parsePace(" 5:27 ")!!, eps)
    @Test fun parsePace_rejectsEmpty() = assertNull(RunMath.parsePace(""))
    @Test fun parsePace_rejectsPartial() = assertNull(RunMath.parsePace("5:"))
    @Test fun parsePace_rejectsJunk() = assertNull(RunMath.parsePace("abc"))
    @Test fun parsePace_rejectsSeconds60Plus() = assertNull(RunMath.parsePace("5:75"))
    @Test fun parsePace_rejectsZero() = assertNull(RunMath.parsePace("0:00"))

    @Test fun parseDuration_hms() = assertEquals(6329.0, RunMath.parseDuration("1:45:29")!!, eps)
    @Test fun parseDuration_ms() = assertEquals(1500.0, RunMath.parseDuration("25:00")!!, eps)
    @Test fun parseDuration_rejectsBadMinutes() = assertNull(RunMath.parseDuration("1:75:00"))
    @Test fun parseDuration_rejectsEmpty() = assertNull(RunMath.parseDuration(""))

    @Test fun parseNumber_ok() = assertEquals(12.5, RunMath.parseNumber("12.5")!!, eps)
    @Test fun parseNumber_comma() = assertEquals(12.5, RunMath.parseNumber("12,5")!!, eps)
    @Test fun parseNumber_rejectsZero() = assertNull(RunMath.parseNumber("0"))
    @Test fun parseNumber_rejectsJunk() = assertNull(RunMath.parseNumber("x"))

    // --- formatting ---
    @Test fun formatPace_basic() = assertEquals("5:00", RunMath.formatPace(300.0))
    @Test fun formatPace_roundsCarry() = assertEquals("8:00", RunMath.formatPace(479.6))
    @Test fun formatPace_halfUp() = assertEquals("5:28", RunMath.formatPace(327.5))
    @Test fun formatDuration_underHour() = assertEquals("25:00", RunMath.formatDuration(1500.0))
    @Test fun formatDuration_overHour() = assertEquals("1:05:09", RunMath.formatDuration(3909.0))

    // --- race ---
    @Test fun half_at_5min() =
        assertEquals("1:45:29", RunMath.formatDuration(RunMath.finishTime(300.0, RunMath.HALF_KM)))
    @Test fun marathon_at_5min() =
        assertEquals("3:30:59", RunMath.formatDuration(RunMath.finishTime(300.0, RunMath.MARATHON_KM)))
    @Test fun tenK_at_5min() =
        assertEquals("50:00", RunMath.formatDuration(RunMath.finishTime(300.0, 10.0)))
    @Test fun requiredPace_5k_in_25() = assertEquals(300.0, RunMath.requiredPace(1500.0, 5.0), eps)

    // --- conversions ---
    @Test fun paceToSpeed_5min() = assertEquals(12.0, RunMath.paceToSpeed(300.0), eps)
    @Test fun speedToPace_12() = assertEquals(300.0, RunMath.speedToPace(12.0), eps)
    @Test fun pacePerKmToMile() =
        assertEquals("8:03", RunMath.formatPace(RunMath.convertPace(300.0, Unit.KM, Unit.MI)))
    @Test fun pacePerMileToKm_roundTrip() =
        assertEquals(300.0, RunMath.convertPace(RunMath.convertPace(300.0, Unit.KM, Unit.MI), Unit.MI, Unit.KM), 1e-9)
    @Test fun kmhToMph() = assertEquals("7.46", "%.2f".format(RunMath.convertSpeed(12.0, Unit.KM, Unit.MI)))
    @Test fun mphToKmh() = assertEquals(16.09344, RunMath.convertSpeed(10.0, Unit.MI, Unit.KM), 1e-9)

    // --- treadmill ---
    @Test fun incline_example() = assertEquals(2.0, RunMath.incline(12.0, 11.0)!!, 0.05)
    @Test fun incline_paceForm_matches() {
        // 22.2 × (treadmill pace ÷ desired pace − 1)
        val viaPace = 22.2 * (327.0 / 300.0 - 1)
        val viaSpeed = RunMath.incline(RunMath.paceToSpeed(300.0), RunMath.paceToSpeed(327.0))!!
        assertEquals(viaPace, viaSpeed, 1e-9)
    }
    @Test fun incline_treadmillFaster_isZero() = assertEquals(0.0, RunMath.incline(11.0, 12.0)!!, eps)
    @Test fun incline_zeroTreadmill_isNull() = assertNull(RunMath.incline(12.0, 0.0))
    @Test fun incline_zeroTarget_isNull() = assertNull(RunMath.incline(0.0, 11.0))

    // --- digit entry (keypads have no ':' key) ---
    @Test fun digitsDisplay_short() = assertEquals("5", RunMath.digitsDisplay("5"))
    @Test fun digitsDisplay_pace() = assertEquals("5:27", RunMath.digitsDisplay("527"))
    @Test fun digitsDisplay_duration() = assertEquals("1:45:29", RunMath.digitsDisplay("14529"))
    @Test fun paceFromDigits_minutesOnly() = assertEquals(300.0, RunMath.paceFromDigits("5")!!, eps)
    @Test fun paceFromDigits_minSec() = assertEquals(327.0, RunMath.paceFromDigits("527")!!, eps)
    @Test fun paceFromDigits_badSeconds() = assertNull(RunMath.paceFromDigits("575"))
    @Test fun paceFromDigits_empty() = assertNull(RunMath.paceFromDigits(""))
    @Test fun durationFromDigits_minutesOnly() = assertEquals(1500.0, RunMath.durationFromDigits("25")!!, eps)
    @Test fun durationFromDigits_hms() = assertEquals(6329.0, RunMath.durationFromDigits("14529")!!, eps)
    @Test fun toDigits_roundTrip() = assertEquals("803", RunMath.toDigits(RunMath.formatPace(482.8)))
}
