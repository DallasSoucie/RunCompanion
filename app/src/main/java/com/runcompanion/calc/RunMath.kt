package com.runcompanion.calc

import kotlin.math.floor

enum class Unit(val label: String, val km: Double) {
    KM("km", 1.0),
    MI("mi", 1.609344),
}

/** All paces are seconds per unit distance; all speeds are units per hour. */
object RunMath {
    const val HALF_KM = 21.0975
    const val MARATHON_KM = 42.195
    const val INCLINE_FACTOR = 22.2
    const val MAX_TYPICAL_INCLINE = 15.0

    private fun roundHalfUp(x: Double): Long = floor(x + 0.5).toLong()

    private fun parseParts(s: String): List<Int>? {
        val parts = s.trim().split(":")
        if (parts.any { it.isEmpty() || it.length > 3 || !it.all(Char::isDigit) }) return null
        return parts.map { it.toInt() }
    }

    /** "m:ss" or "m" → seconds. Null when invalid or zero. */
    fun parsePace(s: String): Double? {
        val p = parseParts(s) ?: return null
        val sec = when (p.size) {
            1 -> p[0] * 60
            2 -> if (p[1] >= 60) return null else p[0] * 60 + p[1]
            else -> return null
        }
        return sec.toDouble().takeIf { it > 0 }
    }

    /** "h:mm:ss" or "m:ss" → seconds. Null when invalid or zero. */
    fun parseDuration(s: String): Double? {
        val p = parseParts(s) ?: return null
        val sec = when (p.size) {
            2 -> if (p[1] >= 60) return null else p[0] * 60 + p[1]
            3 -> if (p[1] >= 60 || p[2] >= 60) return null else p[0] * 3600 + p[1] * 60 + p[2]
            else -> return null
        }
        return sec.toDouble().takeIf { it > 0 }
    }

    /** Positive decimal number; accepts comma as decimal separator. */
    fun parseNumber(s: String): Double? =
        s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }

    // --- Digit-only entry: "527" is shown as "5:27", "14529" as "1:45:29". ---

    /** Inserts a ':' before the last two and last four digits (when present). */
    fun digitsDisplay(digits: String): String {
        val sb = StringBuilder(digits)
        if (digits.length > 4) sb.insert(digits.length - 4, ':')
        if (digits.length > 2) sb.insert(sb.length - 2, ':')
        return sb.toString()
    }

    /** One or two digits mean whole minutes; three or four mean m:ss. */
    fun paceFromDigits(digits: String): Double? =
        if (digits.length > 4) null else parsePace(digitsDisplay(digits))

    /** One or two digits mean whole minutes; otherwise m:ss or h:mm:ss. */
    fun durationFromDigits(digits: String): Double? = when {
        digits.isEmpty() || digits.length > 6 -> null
        digits.length <= 2 -> parseDuration("$digits:00")
        else -> parseDuration(digitsDisplay(digits))
    }

    fun toDigits(formatted: String): String = formatted.filter(Char::isDigit)

    fun formatPace(sec: Double): String {
        val t = roundHalfUp(sec)
        return "%d:%02d".format(t / 60, t % 60)
    }

    fun formatDuration(sec: Double): String {
        val t = roundHalfUp(sec)
        val h = t / 3600
        val m = (t % 3600) / 60
        val s = t % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    fun finishTime(secPerKm: Double, km: Double): Double = secPerKm * km
    fun requiredPace(sec: Double, km: Double): Double = sec / km

    fun paceToSpeed(secPerUnit: Double): Double = 3600.0 / secPerUnit
    fun speedToPace(unitsPerHour: Double): Double = 3600.0 / unitsPerHour

    fun convertPace(sec: Double, from: Unit, to: Unit): Double = sec / from.km * to.km
    fun convertSpeed(v: Double, from: Unit, to: Unit): Double = v * from.km / to.km

    /**
     * Incline % = 22.2 × (target speed ÷ treadmill speed − 1).
     * Equivalent to 22.2 × (treadmill pace ÷ target pace − 1). Never negative.
     */
    fun incline(targetSpeed: Double, treadmillSpeed: Double): Double? {
        if (targetSpeed <= 0 || treadmillSpeed <= 0) return null
        return (INCLINE_FACTOR * (targetSpeed / treadmillSpeed - 1)).coerceAtLeast(0.0)
    }
}
