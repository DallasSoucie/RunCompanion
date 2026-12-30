package com.runcompanion.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.runcompanion.calc.RunMath
import com.runcompanion.calc.Unit

private enum class Field(val label: String, val suffix: String, val entry: Entry) {
    MPH("Miles per hour", "mph", Entry.DECIMAL),
    KMH("Kilometres per hour", "km/h", Entry.DECIMAL),
    PACE_KM("Pace per km", "min/km", Entry.TIME_PACE),
    PACE_MI("Pace per mile", "min/mi", Entry.TIME_PACE),
}

/** Converts what is typed in [f] to km/h, or null when it is not a usable value. */
private fun toKmh(f: Field, text: String): Double? = when (f) {
    Field.MPH -> RunMath.parseNumber(text)?.let { RunMath.convertSpeed(it, Unit.MI, Unit.KM) }
    Field.KMH -> RunMath.parseNumber(text)
    Field.PACE_KM -> RunMath.paceFromDigits(text)?.let { RunMath.paceToSpeed(it) }
    Field.PACE_MI -> RunMath.paceFromDigits(text)?.let { RunMath.convertSpeed(RunMath.paceToSpeed(it), Unit.MI, Unit.KM) }
}

private fun fromKmh(f: Field, kmh: Double): String = when (f) {
    Field.MPH -> "%.2f".format(RunMath.convertSpeed(kmh, Unit.KM, Unit.MI))
    Field.KMH -> "%.2f".format(kmh)
    Field.PACE_KM -> RunMath.toDigits(RunMath.formatPace(RunMath.speedToPace(kmh)))
    Field.PACE_MI -> RunMath.toDigits(RunMath.formatPace(RunMath.speedToPace(RunMath.convertSpeed(kmh, Unit.KM, Unit.MI))))
}

private val COMMON = mapOf(
    Unit.KM to listOf("430", "500", "600"),
    Unit.MI to listOf("700", "800", "900"),
)

@Composable
fun ConvertScreen(unit: Unit) {
    var kmhText by rememberSaved("convert.kmh", "12")
    var edited by rememberSaved("convert.edited", Field.KMH.name)
    var editedText by rememberSaved("convert.editedText", "12.00")

    val editedField = Field.valueOf(edited)
    val kmh = RunMath.parseNumber(kmhText)

    fun textFor(f: Field): String = when {
        f == editedField -> editedText
        kmh == null -> ""
        else -> fromKmh(f, kmh)
    }

    fun onEdit(f: Field, text: String) {
        edited = f.name
        editedText = text
        kmhText = toKmh(f, text)?.toString() ?: ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Tap any value to edit it. The rest update.", style = RC.Label)
        Field.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { f ->
                    ValueCard(f, textFor(f), f == editedField, { onEdit(f, it) }, Modifier.weight(1f))
                }
            }
        }
        Text("Common paces", style = RC.Section, modifier = Modifier.padding(top = 4.dp))
        val chips = COMMON.getValue(unit)
        val paceField = if (unit == Unit.KM) Field.PACE_KM else Field.PACE_MI
        val currentPace = kmh?.let { fromKmh(paceField, it) }
        Segmented(
            options = chips.map { "${RunMath.digitsDisplay(it)} /${unit.label}" },
            selected = chips.indexOf(currentPace),
            onSelect = { onEdit(paceField, chips[it]) },
            modifier = Modifier.fillMaxWidth(),
            background = RC.Card,
        )
    }
}

@Composable
private fun ValueCard(f: Field, text: String, active: Boolean, onChange: (String) -> kotlin.Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val lit = focused || active
    RcCard(modifier, highlighted = lit) {
        Text(f.label, style = RC.Label, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = text,
            onValueChange = { onChange(sanitize(it, f.entry)) },
            singleLine = true,
            textStyle = RC.Big.copy(color = if (lit) RC.Accent else RC.Text),
            cursorBrush = SolidColor(RC.Accent),
            interactionSource = interaction,
            visualTransformation = if (f.entry == Entry.DECIMAL) VisualTransformation.None else ColonTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (f.entry == Entry.DECIMAL) KeyboardType.Decimal else KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            decorationBox = { inner ->
                if (text.isEmpty()) Text(DASH, style = RC.Big.copy(color = RC.Muted))
                inner()
            },
        )
        Spacer(Modifier.height(6.dp))
        Text(f.suffix, style = RC.Label)
    }
}
