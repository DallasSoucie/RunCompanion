package com.runcompanion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.runcompanion.calc.RunMath
import com.runcompanion.calc.Unit

/** A speed and a pace that describe the same thing; editing either updates the other. */
private class SpeedPace(
    private val kmh: MutableState<String>,
    private val edited: MutableState<String>,     // "speed", "pace" or "" (none)
    private val editedText: MutableState<String>,
) {
    val kmhValue: Double? get() = RunMath.parseNumber(kmh.value)

    fun speedText(unit: Unit): String =
        if (edited.value == "speed") editedText.value
        else kmhValue?.let { "%.1f".format(RunMath.convertSpeed(it, Unit.KM, unit)) } ?: ""

    fun paceText(unit: Unit): String =
        if (edited.value == "pace") editedText.value
        else kmhValue?.let { RunMath.toDigits(RunMath.formatPace(RunMath.speedToPace(RunMath.convertSpeed(it, Unit.KM, unit)))) } ?: ""

    fun editSpeed(text: String, unit: Unit) {
        edited.value = "speed"; editedText.value = text
        kmh.value = RunMath.parseNumber(text)?.let { RunMath.convertSpeed(it, unit, Unit.KM).toString() } ?: ""
    }

    fun editPace(text: String, unit: Unit) {
        edited.value = "pace"; editedText.value = text
        kmh.value = RunMath.paceFromDigits(text)?.let { RunMath.convertSpeed(RunMath.paceToSpeed(it), unit, Unit.KM).toString() } ?: ""
    }

    /** After a km/mi switch, show both fields freshly converted from the stored speed. */
    fun clearEdit() { edited.value = "" }
}

@Composable
private fun rememberSpeedPace(key: String, defaultKmh: String) = SpeedPace(
    rememberSaved("$key.kmh", defaultKmh),
    rememberSaved("$key.edited", ""),
    rememberSaved("$key.text", ""),
)

@Composable
fun TreadmillScreen(unit: Unit) {
    val target = rememberSpeedPace("tm.target", "12.0")
    val treadmill = rememberSpeedPace("tm.belt", "11.0")
    OnUnitChange(unit) { _, _ -> target.clearEdit(); treadmill.clearEdit() }

    val t = target.kmhValue
    val b = treadmill.kmhValue
    val incline = if (t != null && b != null) RunMath.incline(t, b) else null
    val flat = t != null && b != null && b >= t

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        InclinePanel(unit, incline, flat, t, b)

        RcCard {
            Text("Target on flat ground", style = RC.Body.copy(fontSize = 19.sp))
            Spacer(Modifier.height(14.dp))
            PairRow(target, unit)
            Spacer(Modifier.height(22.dp))
            Text("On the treadmill", style = RC.Body.copy(fontSize = 19.sp))
            Spacer(Modifier.height(14.dp))
            PairRow(treadmill, unit)
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 2.dp)) {
            InfoIcon()
            Spacer(Modifier.width(10.dp))
            Text("Treadmill already at your target? Run it flat.", style = RC.Label.copy(color = RC.Text.copy(alpha = 0.85f)))
        }
    }
}

@Composable
private fun PairRow(sp: SpeedPace, unit: Unit) {
    val small = RC.Medium.copy(fontSize = 22.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f)) {
            FieldLabel("Speed")
            InputField(sp.speedText(unit), { sp.editSpeed(it, unit) }, Entry.DECIMAL,
                if (unit == Unit.KM) "km/h" else "mph", Modifier.fillMaxWidth(), small)
        }
        Column(Modifier.weight(1f)) {
            FieldLabel("Pace")
            InputField(sp.paceText(unit), { sp.editPace(it, unit) }, Entry.TIME_PACE,
                "min/${unit.label}", Modifier.fillMaxWidth(), small)
        }
    }
}

@Composable
private fun InclinePanel(unit: Unit, incline: Double?, flat: Boolean, targetKmh: Double?, beltKmh: Double?) {
    val dark = RC.OnAccent
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RC.Accent)
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        Text("Set the incline to", style = RC.Label.copy(color = dark, fontSize = 16.sp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(incline?.let { "%.1f".format(it) } ?: DASH, style = RC.Huge)
            Text(" %", style = RC.Huge.copy(fontSize = 26.sp, fontWeight = FontWeight.Medium), modifier = Modifier.padding(bottom = 12.dp))
        }
        val line = when {
            incline == null -> "Enter a target and a treadmill speed or pace."
            flat -> "The treadmill is already at or above your target. Run it flat."
            else -> {
                val tv = RunMath.convertSpeed(targetKmh!!, Unit.KM, unit)
                val bv = RunMath.convertSpeed(beltKmh!!, Unit.KM, unit)
                "22.2 × (%.1f ÷ %.1f − 1) = %.1f%%".format(tv, bv, incline)
            }
        }
        Text(line, style = RC.Body.copy(color = dark, fontFeatureSettings = "tnum"))
        if (incline != null && incline > RunMath.MAX_TYPICAL_INCLINE) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Most treadmills top out at 15%. Try a faster treadmill speed.",
                style = RC.Body.copy(color = dark, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun InfoIcon() {
    val c = RC.Muted
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        drawCircle(c, radius = w / 2 - 1.5f, style = Stroke(width = 3f))
        drawCircle(c, radius = 2.2f, center = Offset(w / 2, w * 0.3f))
        drawLine(c, Offset(w / 2, w * 0.45f), Offset(w / 2, w * 0.74f), strokeWidth = 3f)
    }
}
