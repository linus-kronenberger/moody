package org.moody.project

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.moody.project.habit.HabitStore
import org.moody.project.habit.InMemoryHabitStorage
import org.moody.project.habit.SimpleDate
import org.moody.project.habit.sampleHabits
import org.moody.project.ui.AppDestination
import org.moody.project.ui.PlatformStyle
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class ScreenshotGeneratorTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Fixed Wednesday (2026-12-02) so Mon-Sun week is always deterministic in screenshots
    private val fixedWednesday = SimpleDate.toEpochDay(2026, 12, 2)

    private fun outputDir(): File {
        val cwd = File(System.getProperty("user.dir") ?: ".")
        val repoRoot = if (cwd.name == "shared") cwd.parentFile else cwd
        return File(repoRoot, "docs/screenshots").apply { mkdirs() }
    }

    private fun captureView(
        fileName: String,
        platformStyle: PlatformStyle,
        destination: AppDestination,
        draftTitle: String = "",
    ) {
        val store = HabitStore(
            todayEpochDay = fixedWednesday,
            storage = InMemoryHabitStorage(),
            initialHabits = sampleHabits(fixedWednesday),
        )

        composeRule.setContent {
            Box(modifier = Modifier.fillMaxSize()) {
                App(
                    platformStyle = platformStyle,
                    initialDestination = destination,
                    initialDraftTitle = draftTitle,
                    store = store,
                )
            }
        }
        composeRule.waitForIdle()

        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val outFile = File(outputDir(), fileName)
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        assert(outFile.exists() && outFile.length() > 1024) {
            "Expected non-empty screenshot at ${outFile.absolutePath}"
        }
    }

    @Test
    fun renderAndroidRoutines() {
        captureView(
            fileName = "android_routines.png",
            platformStyle = PlatformStyle.ANDROID,
            destination = AppDestination.ROUTINES,
        )
    }

    @Test
    fun renderAndroidAddRoutine() {
        captureView(
            fileName = "android_add_routine.png",
            platformStyle = PlatformStyle.ANDROID,
            destination = AppDestination.ADD_ROUTINE,
            draftTitle = "15 Min. Dehnen",
        )
    }

    @Test
    fun renderAndroidWeeklyStats() {
        captureView(
            fileName = "android_weekly_stats.png",
            platformStyle = PlatformStyle.ANDROID,
            destination = AppDestination.WEEKLY_STATS,
        )
    }

    @Test
    @Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
    fun renderIosRoutines() {
        captureView(
            fileName = "ios_routines.png",
            platformStyle = PlatformStyle.IOS,
            destination = AppDestination.ROUTINES,
        )
    }

    @Test
    @Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
    fun renderIosAddRoutine() {
        captureView(
            fileName = "ios_add_routine.png",
            platformStyle = PlatformStyle.IOS,
            destination = AppDestination.ADD_ROUTINE,
            draftTitle = "15 Min. Dehnen",
        )
    }

    @Test
    @Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
    fun renderIosWeeklyStats() {
        captureView(
            fileName = "ios_weekly_stats.png",
            platformStyle = PlatformStyle.IOS,
            destination = AppDestination.WEEKLY_STATS,
        )
    }
}
