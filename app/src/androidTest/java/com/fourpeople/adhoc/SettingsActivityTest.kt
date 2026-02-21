package com.fourpeople.adhoc

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test for SettingsActivity to ensure settings screen displays correctly.
 */
@RunWith(AndroidJUnit4::class)
class SettingsActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule<SettingsActivity>(
        Intent(ApplicationProvider.getApplicationContext(), SettingsActivity::class.java)
    )

    @Test
    fun testPanicWarningTypeGroupDisplayed() {
        // Verify panic mode warning type options are present
        onView(withId(R.id.panicWarningTypeGroup))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testPanicAutoDataSwitchDisplayed() {
        // Verify panic auto-data switch is present
        onView(withId(R.id.panicAutoDataSwitch))
            .check(matches(isDisplayed()))
    }
}
