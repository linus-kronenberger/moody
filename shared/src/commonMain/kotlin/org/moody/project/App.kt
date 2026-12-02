package org.moody.project

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.moody.project.habit.HabitStore
import org.moody.project.ui.AddHabitScreen
import org.moody.project.ui.AppDestination
import org.moody.project.ui.GlassColors
import org.moody.project.ui.LiquidGlassBackdrop
import org.moody.project.ui.PlatformStyle
import org.moody.project.ui.RoutinesDashboardScreen
import org.moody.project.ui.WeeklyStatsScreen
import org.moody.project.ui.currentPlatformStyle

private val MoodyColorScheme = lightColorScheme(
    primary = GlassColors.IosTint,
    onPrimary = Color.White,
    background = Color(0xFFEDF2FB),
    surface = Color(0xFFF8FAFF),
    onBackground = GlassColors.InkPrimary,
    onSurface = GlassColors.InkPrimary,
)

@Composable
@Preview
fun App(
    platformStyle: PlatformStyle = currentPlatformStyle(),
    initialDestination: AppDestination = AppDestination.ROUTINES,
    initialDraftTitle: String = "",
    store: HabitStore = remember { HabitStore() },
) {
    var destination by remember(initialDestination) { mutableStateOf(initialDestination) }

    MaterialTheme(colorScheme = MoodyColorScheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiquidGlassBackdrop(platformStyle = platformStyle)

            Crossfade(targetState = destination, label = "MoodyNavigation") { screen ->
                when (screen) {
                    AppDestination.ROUTINES -> RoutinesDashboardScreen(
                        store = store,
                        platformStyle = platformStyle,
                        onAddClick = { destination = AppDestination.ADD_ROUTINE },
                        onOpenStats = { destination = AppDestination.WEEKLY_STATS },
                    )

                    AppDestination.ADD_ROUTINE -> AddHabitScreen(
                        week = store.currentWeek,
                        platformStyle = platformStyle,
                        initialTitle = initialDraftTitle,
                        onDismiss = { destination = AppDestination.ROUTINES },
                        onSave = { title, emoji, accent ->
                            store.addHabit(title = title, emoji = emoji, accent = accent)
                            destination = AppDestination.ROUTINES
                        },
                    )

                    AppDestination.WEEKLY_STATS -> WeeklyStatsScreen(
                        store = store,
                        platformStyle = platformStyle,
                        onSelectRoutines = { destination = AppDestination.ROUTINES },
                        onAddClick = { destination = AppDestination.ADD_ROUTINE },
                    )
                }
            }
        }
    }
}