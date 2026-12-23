package com.eightharsh.eightharsh.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The everyday path through eight: open it, go to the app list, scroll, switch a tab, type a search,
 * and come back. Code used along this path is what the profile tells Android to compile ahead of time.
 */
// Before the next recording: this fresh app opens on first-time setup, so the journey must step through
// onboarding before it reaches Home, or the profile will cover the setup screens instead.
// A throwaway app of its own: Gradle uninstalls it after recording, so it must never be .dev or the real launcher
private const val TEST_APP_ID = "com.eightharsh.eightharsh.profile"

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun everydayUse() = rule.collect(
        // Recording builds always install as the test app (see app/build.gradle.kts)
        packageName = InstrumentationRegistry.getArguments().getString("targetAppId") ?: TEST_APP_ID,
        includeInStartupProfile = true,
    ) {
        // Not pressHome(): eight may not be the default home app, and the chooser would get in the way
        startActivityAndWait()
        val width = device.displayWidth
        val height = device.displayHeight

        // Home -> app list
        device.swipe((width * 0.85).toInt(), height / 2, (width * 0.15).toInt(), height / 2, 20)
        device.waitForIdle()

        // Scroll the list down and back up
        repeat(3) {
            device.swipe(width / 2, (height * 0.8).toInt(), width / 2, (height * 0.25).toInt(), 15)
            device.waitForIdle()
        }
        repeat(3) {
            device.swipe(width / 2, (height * 0.25).toInt(), width / 2, (height * 0.8).toInt(), 15)
            device.waitForIdle()
        }

        // Switch group tabs, if there are any
        device.findObject(By.text("All"))?.click()
        device.waitForIdle()

        // Search, including the calculator
        device.findObject(By.text("Search"))?.let { search ->
            search.click()
            device.wait(Until.hasObject(By.focused(true)), 2_000)
            device.findObject(By.focused(true))?.text = "12*3"
            device.waitForIdle()
            device.findObject(By.focused(true))?.text = "c"
            device.waitForIdle()
            device.pressBack()
            device.pressBack()
        }

        // App list -> Home
        device.swipe((width * 0.15).toInt(), height / 2, (width * 0.85).toInt(), height / 2, 20)
        device.waitForIdle()
    }
}
