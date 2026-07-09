package com.example.androiddashboardtest.screens

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.example.androiddashboardtest.MainActivity
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GameAreaTest {
    @get: Rule
    val testRule = createComposeRule()

    @Before
    fun setUp() {
        testRule.setContent {
            GameArea({}, {}, {}, {}, PlayerType.PLAYER, 1)
        }
    }

    @Test
    fun gameArea() {
        testRule.onNodeWithTag("Red_Side")
            .assertExists()
            .performClick()
        testRule.onNodeWithTag("Blue_Side")
            .assertExists()
            .performClick()
        testRule.onNodeWithTag("FinalTurnBtn")
            .performClick()
    }

}
