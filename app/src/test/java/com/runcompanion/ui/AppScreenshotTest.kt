package com.runcompanion.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onFirst
import com.github.takahirom.roborazzi.captureRoboImage
import com.runcompanion.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class AppScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun shot(name: String) = rule.onRoot().captureRoboImage("../screenshots/$name.png")

    @Test fun walkThroughAllScreens() {
        // Race: defaults (5:00 /km) match the mockup.
        rule.onNodeWithText("1:45:29").assertExists()
        rule.onNodeWithText("3:30:59").assertExists()
        rule.onNodeWithText("1:15:00").assertExists()
        shot("1-race-pace-to-time")

        // Unit flip converts the entered pace: 5:00/km → 8:03/mi, times unchanged.
        rule.onNodeWithText("mi").performClick()
        rule.onNodeWithText("min/mi").assertExists()
        rule.onNodeWithText("1:45:29").assertExists()
        rule.onNodeWithText("1:15:00").assertExists() // custom 15 km shown as 9.3 mi keeps its exact time
        shot("2-race-miles")
        rule.onNodeWithText("km").performClick()

        // Time → Pace: half in 1:45:29 → 5:00/km.
        rule.onNodeWithText("Time → Pace").performClick()
        rule.onAllNodesWithText("5:00").onFirst().assertExists()
        shot("3-race-time-to-pace")
        rule.onNodeWithText("Pace → Time").performClick()

        // Convert
        rule.onNodeWithText("Convert").performClick()
        rule.onNodeWithText("7.46").assertExists()
        rule.onNodeWithText("8:03").assertExists()
        shot("4-convert")
        rule.onNodeWithText("4:30 /km").performClick()
        rule.onNodeWithText("13.33").assertExists()
        shot("5-convert-430")

        // Treadmill: 12.0 target, 11.0 belt → 2.0%
        rule.onNodeWithText("Treadmill").performClick()
        rule.onNodeWithText("2.0").assertExists()
        rule.onNodeWithText("527").assertExists() // belt pace digits shown as 5:27
        shot("6-treadmill")

        // Treadmill faster than target → 0.0 and run-flat message
        rule.onNodeWithText("11.0").performTextReplacement("13")
        rule.onNodeWithText("0.0").assertExists()
        shot("7-treadmill-flat")
    }
}
