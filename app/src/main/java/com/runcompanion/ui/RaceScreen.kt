package com.runcompanion.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.runcompanion.calc.RunMath
import com.runcompanion.calc.Unit

private data class Race(val name: String, val km: Double)

private val RACES = listOf(
    Race("5K", 5.0),
    Race("10K", 10.0),
    Race("Half marathon", RunMath.HALF_KM),
    Race("Marathon", RunMath.MARATHON_KM),
)

private fun distanceLabel(km: Double, unit: Unit): String {
    val d = km / unit.km
    val s = if (d == Math.floor(d)) "%.0f".format(d) else "%.1f".format(d)
    return "$s ${unit.label}"
}

@Composable
fun RaceScreen(unit: Unit) {
    var mode by rememberSaved("race.mode", "0")
    var paceDigits by rememberSaved("race.pace", "500")          // what is shown, per current unit
    var paceExact by rememberSaved("race.paceKm", "300")         // exact sec/km, survives unit flips
    var customDist by rememberSaved("race.custom", "15")        // what is shown, in current unit
    var customExact by rememberSaved("race.customKm", "15")     // exact km, survives unit flips
    var raceIndex by rememberSaved("race.target", "2")          // 0..3 races, 4 = custom
    var timeDigits by rememberSaved("race.time", "14529")

    OnUnitChange(unit) { _, to ->
        paceExact.toDoubleOrNull()?.let {
            paceDigits = RunMath.toDigits(RunMath.formatPace(RunMath.convertPace(it, Unit.KM, to)))
        }
        customExact.toDoubleOrNull()?.let {
            customDist = "%.1f".format(it / to.km).removeSuffix(".0")
        }
    }

    val customKm = customExact.toDoubleOrNull()
    val setCustom: (String) -> kotlin.Unit = {
        customDist = it
        customExact = RunMath.parseNumber(it)?.let { d -> (d * unit.km).toString() } ?: ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        RcCard(padding = 20) {
            Segmented(
                options = listOf("Pace → Time", "Time → Pace"),
                selected = mode.toInt(),
                onSelect = { mode = it.toString() },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            if (mode == "0") {
                FieldLabel("Your pace")
                InputField(paceDigits, {
                    paceDigits = it
                    paceExact = RunMath.paceFromDigits(it)?.let { p -> RunMath.convertPace(p, unit, Unit.KM).toString() } ?: ""
                }, Entry.TIME_PACE, "min/${unit.label}", Modifier.fillMaxWidth())
            } else {
                FieldLabel("Race distance")
                Segmented(
                    options = listOf("5K", "10K", "Half", "Full", "Custom"),
                    selected = raceIndex.toInt(),
                    onSelect = { raceIndex = it.toString() },
                    modifier = Modifier.fillMaxWidth(),
                    background = RC.Field,
                    height = 44,
                )
                if (raceIndex == "4") {
                    Spacer(Modifier.height(12.dp))
                    InputField(customDist, setCustom, Entry.DECIMAL, unit.label, Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(16.dp))
                FieldLabel("Goal time")
                InputField(timeDigits, { timeDigits = it }, Entry.TIME_DURATION, "h:mm:ss", Modifier.fillMaxWidth())
            }
        }

        if (mode == "0") PaceToTime(unit, paceExact.toDoubleOrNull(), customDist, customKm, setCustom)
        else TimeToPace(unit, raceIndex.toInt(), customKm, timeDigits)
    }
}

@Composable
private fun PaceToTime(
    unit: Unit,
    paceSecPerKm: Double?,
    customDist: String,
    customKm: Double?,
    onCustomDist: (String) -> kotlin.Unit,
) {
    fun timeFor(km: Double?) =
        if (paceSecPerKm == null || km == null) DASH
        else RunMath.formatDuration(RunMath.finishTime(paceSecPerKm, km))

    Text("Finish times", style = RC.Section, modifier = Modifier.padding(top = 4.dp))
    RACES.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            row.forEach { race ->
                RcCard(Modifier.weight(1f)) {
                    Text(race.name, style = RC.Label)
                    Spacer(Modifier.height(6.dp))
                    Text(timeFor(race.km), style = RC.Big, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Text(distanceLabel(race.km, unit), style = RC.Label)
                }
            }
        }
    }
    RcCard(padding = 16) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Custom", style = RC.Body.copy(fontSize = 18.sp))
            Spacer(Modifier.width(12.dp))
            InputField(
                customDist, onCustomDist, Entry.DECIMAL, unit.label,
                Modifier.width(120.dp), textStyle = RC.Body.copy(fontSize = 18.sp),
            )
            Spacer(Modifier.weight(1f))
            Text(timeFor(customKm), style = RC.Medium.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold))
        }
    }
}

@Composable
private fun TimeToPace(unit: Unit, raceIndex: Int, customKm: Double?, timeDigits: String) {
    val km = if (raceIndex in RACES.indices) RACES[raceIndex].km else customKm
    val time = RunMath.durationFromDigits(timeDigits)
    val secPerKm = if (km == null || time == null) null else RunMath.requiredPace(time, km)
    val other = if (unit == Unit.KM) Unit.MI else Unit.KM

    fun paceIn(u: Unit) = secPerKm?.let { RunMath.formatPace(RunMath.convertPace(it, Unit.KM, u)) } ?: DASH
    fun speedIn(u: Unit) = secPerKm?.let {
        "%.1f".format(RunMath.paceToSpeed(RunMath.convertPace(it, Unit.KM, u)))
    } ?: DASH

    Text("Pace needed", style = RC.Section, modifier = Modifier.padding(top = 4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        listOf(unit, other).forEach { u ->
            RcCard(Modifier.weight(1f), highlighted = u == unit) {
                Text("Pace per ${if (u == Unit.KM) "km" else "mile"}", style = RC.Label)
                Spacer(Modifier.height(6.dp))
                Text(paceIn(u), style = RC.Big.copy(color = if (u == unit) RC.Accent else RC.Text))
                Spacer(Modifier.height(6.dp))
                Text("min/${u.label}", style = RC.Label)
            }
        }
    }
    RcCard(Modifier.fillMaxWidth(), padding = 18) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Speed", style = RC.Body.copy(fontSize = 18.sp))
            Spacer(Modifier.weight(1f))
            Text(
                "${speedIn(Unit.KM)} km/h  ·  ${speedIn(Unit.MI)} mph",
                style = TextStyle(fontSize = 18.sp, color = RC.Text, fontFeatureSettings = "tnum"),
            )
        }
    }
}
