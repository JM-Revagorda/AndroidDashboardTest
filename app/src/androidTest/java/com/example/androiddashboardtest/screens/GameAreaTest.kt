package com.example.androiddashboardtest.screens

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androiddashboardtest.MainActivity
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.MusicManager
import com.example.androiddashboardtest.miscellaneous.initializeMusic
import com.example.androiddashboardtest.miscellaneous.musicLoopList
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GameAreaTest {
    @get: Rule
    val testRule = createComposeRule()

    enum class PlayerType{
        PLAYER,
        ENEMY
    }

    @Before
    fun setUp() {

    }

    @Test
    fun gameArea() {
    }

}
