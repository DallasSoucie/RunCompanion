package com.runcompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.runcompanion.calc.Unit
import com.runcompanion.ui.ConvertScreen
import com.runcompanion.ui.RC
import com.runcompanion.ui.RaceScreen
import com.runcompanion.ui.RunCompanionTheme
import com.runcompanion.ui.Segmented
import com.runcompanion.ui.TreadmillScreen
import com.runcompanion.ui.rememberSaved

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent { RunCompanionTheme { App() } }
    }
}

private enum class Tab(val label: String) { RACE("Race"), CONVERT("Convert"), TREADMILL("Treadmill") }

@Composable
private fun App() {
    var unitName by rememberSaved("unit", Unit.KM.name)
    var tabName by rememberSaved("tab", Tab.RACE.name)
    val unit = Unit.valueOf(unitName)
    val tab = Tab.valueOf(tabName)
    val focus = LocalFocusManager.current

    Column(
        Modifier
            .fillMaxSize()
            .background(RC.Bg)
            // Tapping empty space dismisses the keyboard.
            .clickable(remember { MutableInteractionSource() }, indication = null) { focus.clearFocus() },
    ) {
        Column(
            Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("RunCompanion", style = RC.Title, modifier = Modifier.weight(1f), maxLines = 1)
                Segmented(
                    options = listOf("km", "mi"),
                    selected = unit.ordinal,
                    onSelect = { unitName = Unit.entries[it].name },
                    modifier = Modifier.width(132.dp),
                    background = RC.Card,
                    height = 44,
                )
            }
            Spacer(Modifier.height(24.dp))
            when (tab) {
                Tab.RACE -> RaceScreen(unit)
                Tab.CONVERT -> ConvertScreen(unit)
                Tab.TREADMILL -> TreadmillScreen(unit)
            }
            Spacer(Modifier.height(28.dp))
        }
        BottomBar(tab) { focus.clearFocus(); tabName = it.name }
    }
}

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> kotlin.Unit) {
    Column(Modifier.fillMaxWidth().background(RC.Card)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF3F464F)))
        Row(Modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(vertical = 10.dp)) {
            Tab.entries.forEach { t ->
                val color = if (t == selected) RC.Accent else RC.Muted
                Column(
                    Modifier.weight(1f).clickable { onSelect(t) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(Modifier.size(28.dp)) {
                        when (t) {
                            Tab.RACE -> stopwatch(color)
                            Tab.CONVERT -> swapArrows(color)
                            Tab.TREADMILL -> incline(color)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(t.label, style = RC.Label.copy(color = color, fontSize = 13.sp))
                }
            }
        }
    }
}

private fun DrawScope.stroke() = Stroke(width = size.width * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.stopwatch(c: Color) {
    val w = size.width
    val st = stroke()
    drawCircle(c, radius = w * 0.34f, center = Offset(w / 2, w * 0.57f), style = st)
    drawLine(c, Offset(w * 0.4f, w * 0.1f), Offset(w * 0.6f, w * 0.1f), st.width, StrokeCap.Round)
    drawLine(c, Offset(w / 2, w * 0.57f), Offset(w * 0.6f, w * 0.44f), st.width, StrokeCap.Round)
}

private fun DrawScope.swapArrows(c: Color) {
    val w = size.width
    val p = Path().apply {
        moveTo(w * 0.15f, w * 0.33f); lineTo(w * 0.85f, w * 0.33f)
        moveTo(w * 0.68f, w * 0.16f); lineTo(w * 0.85f, w * 0.33f); lineTo(w * 0.68f, w * 0.5f)
        moveTo(w * 0.85f, w * 0.67f); lineTo(w * 0.15f, w * 0.67f)
        moveTo(w * 0.32f, w * 0.5f); lineTo(w * 0.15f, w * 0.67f); lineTo(w * 0.32f, w * 0.84f)
    }
    drawPath(p, c, style = stroke())
}

private fun DrawScope.incline(c: Color) {
    val w = size.width
    val p = Path().apply {
        moveTo(w * 0.12f, w * 0.82f); lineTo(w * 0.88f, w * 0.82f); lineTo(w * 0.88f, w * 0.22f); close()
    }
    drawPath(p, c, style = stroke())
}
