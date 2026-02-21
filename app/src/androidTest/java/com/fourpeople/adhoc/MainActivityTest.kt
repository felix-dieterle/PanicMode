package com.fourpeople.adhoc

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test for MainActivity to ensure the main screen renders correctly
 * and basic interactions work as expected.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testMainActivityLaunches() {
        // Verify main UI elements are displayed
        onView(withId(R.id.titleTextView))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testPanicModeButtonDisplayed() {
        // Verify panic mode button is present
        onView(withId(R.id.panicModeButton))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.activate_panic)))
    }

    @Test
    fun testSettingsButtonDisplayed() {
        // Verify settings button is accessible
        onView(withId(R.id.settingsButton))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testLogButtonDisplayed() {
        // Verify log button is accessible
        onView(withId(R.id.logButton))
            .check(matches(isDisplayed()))
    }
}
