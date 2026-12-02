package org.moody.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.moody.project.habit.CurrentWeek
import org.moody.project.habit.Habit
import org.moody.project.habit.HabitStore
import org.moody.project.habit.WeekDayInfo

enum class AppDestination {
    ROUTINES,
    ADD_ROUTINE,
    WEEKLY_STATS,
}

@Composable
fun RoutinesDashboardScreen(
    store: HabitStore,
    platformStyle: PlatformStyle,
    onAddClick: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    val week = store.currentWeek
    val totalWeekly = store.totalWeeklyCheckIns()
    val primaryTint = if (isIos) GlassColors.IosTint else GlassColors.AndroidPrimary

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = if (isIos) 16.dp else 14.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Moody",
                                fontSize = if (isIos) 34.sp else 30.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isIos) (-0.8).sp else (-0.4).sp,
                                color = GlassColors.InkPrimary,
                            )
                            Text(
                                text = "Deine Routinen · Mo – So",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = GlassColors.InkSecondary,
                            )
                        }
                        LiquidGlassPill(
                            platformStyle = platformStyle,
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Text(
                                text = week.formattedRange(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GlassColors.InkPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            // Hero Weekly Summary Glass Card
            item(key = "hero-summary") {
                val activeHabits = store.habits.size
                val targetDays = (activeHabits * 7).coerceAtLeast(1)
                val completedSlots = store.habits.sumOf { it.completedDaysInWeek(week) }
                val progress = (completedSlots.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f)

                LiquidGlassCard(
                    platformStyle = platformStyle,
                    accentTint = primaryTint,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenStats,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "AKTUELLE WOCHE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp,
                                    color = primaryTint,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "$totalWeekly× erledigt",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GlassColors.InkPrimary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(primaryTint.copy(alpha = 0.12f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.7f),
                                        RoundedCornerShape(16.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = "$activeHabits Routinen",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryTint,
                                )
                            }
                        }

                        // Glass progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.55f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceAtLeast(0.04f))
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                primaryTint,
                                                Color(0xFF38BDF8),
                                                Color(0xFF818CF8),
                                            )
                                        )
                                    ),
                            )
                        }
                    }
                }
            }

            if (store.habits.isEmpty()) {
                item(key = "empty") {
                    LiquidGlassCard(
                        platformStyle = platformStyle,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(text = "✨", fontSize = 36.sp)
                            Text(
                                text = "Noch keine Routinen",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlassColors.InkPrimary,
                            )
                            Text(
                                text = "Tippe auf +, um deine erste Routine anzulegen.",
                                fontSize = 14.sp,
                                color = GlassColors.InkSecondary,
                            )
                        }
                    }
                }
            } else {
                items(store.habits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        week = week,
                        platformStyle = platformStyle,
                        onToggleDay = { epochDay -> store.toggleDay(habit.id, epochDay) },
                        onIncrementToday = { store.incrementDay(habit.id) },
                    )
                }
            }
        }

        // Soft atmospheric bottom fade + Floating Liquid Glass / Material 3 Bottom Navigation Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFFE7EFFC).copy(alpha = 0.82f),
                            Color(0xFFE3ECFA).copy(alpha = 0.96f),
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            LiquidGlassBottomNavigation(
                platformStyle = platformStyle,
                activeDestination = AppDestination.ROUTINES,
                onSelectRoutines = {},
                onSelectStats = onOpenStats,
                onAddClick = onAddClick,
            )
        }
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    week: CurrentWeek,
    platformStyle: PlatformStyle,
    onToggleDay: (Long) -> Unit,
    onIncrementToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = habit.accent.palette()
    val weeklyCount = habit.weeklyCount(week)

    LiquidGlassCard(
        platformStyle = platformStyle,
        accentTint = palette.primary,
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_card_${habit.id}"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    // Luminous emoji orb
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        palette.softGlow.copy(alpha = 0.45f),
                                        palette.primary.copy(alpha = 0.14f),
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = habit.emoji, fontSize = 20.sp)
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = habit.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassColors.InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$weeklyCount× diese Woche",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.deepText,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Quick "+1" check-in glass pill
                LiquidGlassPill(
                    platformStyle = platformStyle,
                    tint = palette.primary,
                    selected = true,
                    onClick = onIncrementToday,
                    modifier = Modifier.testTag("habit_increment_${habit.id}"),
                ) {
                    Text(
                        text = "+1",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            // Monday to Sunday interactive row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                week.days.forEach { dayInfo ->
                    WeekdayCheckBubble(
                        dayInfo = dayInfo,
                        count = habit.countOnDay(dayInfo.epochDay),
                        palette = palette,
                        platformStyle = platformStyle,
                        onClick = { onToggleDay(dayInfo.epochDay) },
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekdayCheckBubble(
    dayInfo: WeekDayInfo,
    count: Int,
    palette: AccentPalette,
    platformStyle: PlatformStyle,
    onClick: () -> Unit,
) {
    val isDone = count > 0
    val isIos = platformStyle == PlatformStyle.IOS
    val bubbleShape = if (isIos) CircleShape else RoundedCornerShape(14.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = dayInfo.weekday.shortLabel,
            fontSize = 11.sp,
            fontWeight = if (dayInfo.isToday) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (dayInfo.isToday) palette.deepText else GlassColors.InkMuted,
        )

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(bubbleShape)
                .background(
                    when {
                        isDone -> Brush.verticalGradient(
                            listOf(
                                palette.softGlow.copy(alpha = 0.95f),
                                palette.primary,
                            )
                        )
                        dayInfo.isToday -> Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.88f),
                                palette.softGlow.copy(alpha = 0.22f),
                            )
                        )
                        else -> Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isIos) 0.56f else 0.72f),
                                Color.White.copy(alpha = if (isIos) 0.30f else 0.50f),
                            )
                        )
                    }
                )
                .border(
                    width = if (dayInfo.isToday && !isDone) 1.6.dp else 1.dp,
                    color = when {
                        isDone -> Color.White.copy(alpha = 0.78f)
                        dayInfo.isToday -> palette.primary.copy(alpha = 0.85f)
                        else -> Color.White.copy(alpha = 0.75f)
                    },
                    shape = bubbleShape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            when {
                count > 1 -> Text(
                    text = "${count}×",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                count == 1 -> Text(
                    text = "✓",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                else -> Text(
                    text = dayInfo.date.dayOfMonth.toString(),
                    fontSize = 12.sp,
                    fontWeight = if (dayInfo.isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (dayInfo.isToday) palette.deepText else GlassColors.InkSecondary,
                )
            }
        }
    }
}

@Composable
fun LiquidGlassBottomNavigation(
    platformStyle: PlatformStyle,
    activeDestination: AppDestination,
    onSelectRoutines: () -> Unit,
    onSelectStats: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    val primaryTint = if (isIos) GlassColors.IosTint else GlassColors.AndroidPrimary

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Floating Liquid Glass Tab Capsule
        LiquidGlassPill(
            platformStyle = platformStyle,
            shape = if (isIos) CircleShape else RoundedCornerShape(24.dp),
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavCapsuleItem(
                    label = "Routinen",
                    icon = "◎",
                    selected = activeDestination == AppDestination.ROUTINES,
                    accent = primaryTint,
                    isIos = isIos,
                    onClick = onSelectRoutines,
                    modifier = Modifier.weight(1f),
                )
                NavCapsuleItem(
                    label = "Woche",
                    icon = "▤",
                    selected = activeDestination == AppDestination.WEEKLY_STATS,
                    accent = primaryTint,
                    isIos = isIos,
                    onClick = onSelectStats,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Detached Floating Liquid Glass "+" Orb (iOS) or Material 3 Extended FAB (Android)
        if (isIos) {
            LiquidGlassPill(
                platformStyle = platformStyle,
                tint = primaryTint,
                selected = true,
                shape = CircleShape,
                onClick = onAddClick,
                modifier = Modifier
                    .size(60.dp)
                    .testTag("add_habit_button"),
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                )
            }
        } else {
            LiquidGlassPill(
                platformStyle = platformStyle,
                tint = primaryTint,
                selected = true,
                shape = RoundedCornerShape(18.dp),
                onClick = onAddClick,
                modifier = Modifier
                    .height(60.dp)
                    .testTag("add_habit_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "+",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Neu",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun NavCapsuleItem(
    label: String,
    icon: String,
    selected: Boolean,
    accent: Color,
    isIos: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemShape = if (isIos) CircleShape else RoundedCornerShape(19.dp)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(itemShape)
            .background(
                if (selected) {
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = if (isIos) 0.18f else 0.14f),
                            accent.copy(alpha = if (isIos) 0.10f else 0.08f),
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) Color.White.copy(alpha = 0.85f) else Color.Transparent,
                shape = itemShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = icon,
                fontSize = 15.sp,
                color = if (selected) accent else GlassColors.InkMuted,
            )
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else GlassColors.InkSecondary,
            )
        }
    }
}
