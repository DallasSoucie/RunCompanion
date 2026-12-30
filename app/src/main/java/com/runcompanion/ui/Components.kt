package com.runcompanion.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.runcompanion.calc.RunMath
import com.runcompanion.calc.Unit

const val DASH = "—"

// ---------- persistence ----------

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("runcompanion", Context.MODE_PRIVATE)
    fun get(key: String, default: String): String = sp.getString(key, default) ?: default
    fun put(key: String, value: String) = sp.edit().putString(key, value).apply()
}

/** A string state that is saved to preferences on every change. */
@Composable
fun rememberSaved(key: String, default: String): MutableState<String> {
    val prefs = Prefs(LocalContext.current)
    val state = remember { mutableStateOf(prefs.get(key, default)) }
    LaunchedEffect(state.value) { prefs.put(key, state.value) }
    return state
}

/** Runs [onChange] with (old, new) when the km/mi unit flips, so unit-bound inputs can be converted. */
@Composable
fun OnUnitChange(unit: Unit, onChange: (from: Unit, to: Unit) -> kotlin.Unit) {
    val last = remember { mutableStateOf(unit) }
    LaunchedEffect(unit) {
        if (last.value != unit) {
            onChange(last.value, unit)
            last.value = unit
        }
    }
}

// ---------- input formatting ----------

/** Shows digit-only input with colons ("527" → "5:27"). */
object ColonTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val shown = RunMath.digitsDisplay(raw)
        val colonsAt = buildList {
            if (raw.length > 4) add(raw.length - 4)
            if (raw.length > 2) add(raw.length - 2)
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset + colonsAt.count { it <= offset }
            override fun transformedToOriginal(offset: Int): Int {
                val o = offset.coerceIn(0, shown.length)
                return (o - shown.substring(0, o).count { it == ':' }).coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

enum class Entry(val maxLen: Int) { TIME_PACE(4), TIME_DURATION(6), DECIMAL(6) }

fun sanitize(input: String, entry: Entry): String = when (entry) {
    Entry.DECIMAL -> {
        val cleaned = input.replace(',', '.').filter { it.isDigit() || it == '.' }
        val firstDot = cleaned.indexOf('.')
        val oneDot = if (firstDot < 0) cleaned
        else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
        oneDot.take(entry.maxLen)
    }
    else -> input.filter(Char::isDigit).take(entry.maxLen)
}

// ---------- building blocks ----------

@Composable
fun RcCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Int = 20,
    content: @Composable ColumnScope.() -> kotlin.Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .clip(shape)
            .background(RC.Card)
            .then(if (highlighted) Modifier.border(2.dp, RC.Accent, shape) else Modifier)
            .padding(padding.dp),
        content = content,
    )
}

@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> kotlin.Unit,
    modifier: Modifier = Modifier,
    background: Color = RC.Field,
    height: Int = 48,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) RC.Accent else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = ((height - 26) / 2).dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = RC.Body.copy(color = if (sel) RC.OnAccent else RC.Muted, textAlign = TextAlign.Center), maxLines = 1)
            }
        }
    }
}

/** Dark input box with a unit suffix, as in the mockups. */
@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> kotlin.Unit,
    entry: Entry,
    suffix: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = RC.Medium,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(14.dp)
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(sanitize(it, entry)) },
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(RC.Accent),
        interactionSource = interaction,
        visualTransformation = if (entry == Entry.DECIMAL) VisualTransformation.None else ColonTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (entry == Entry.DECIMAL) KeyboardType.Decimal else KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
        ),
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(RC.Field)
                    .border(1.5.dp, if (focused) RC.Accent else RC.FieldBorder, shape)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { inner() }
                Text(suffix, style = RC.Label.copy(color = RC.Muted))
            }
        },
    )
}

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) =
    Text(text, style = RC.Label, modifier = modifier.padding(bottom = 8.dp))
