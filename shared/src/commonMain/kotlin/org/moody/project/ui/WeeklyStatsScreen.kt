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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.moody.project.habit.HabitStore

@Composable
fun WeeklyStatsScreen(
    store: HabitStore,
    platformStyle: PlatformStyle,
    onSelectRoutines: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isIos = platformStyle == PlatformStyle.IOS
    val primaryTint = if (isIos) GlassColors.IosTint else GlassColors.AndroidPrimary
    val week = store.currentWeek
    val dailyTotals = store.dailyTotalsInWeek()
    val maxDayCount = (dailyTotals.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val sortedHabits = store.habits.sortedByDescending { it.weeklyCount(week) }
    val maxHabitCount = (sortedHabits.maxOfOrNull { it.weeklyCount(week) } ?: 1).coerceAtLeast(1)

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
            item(key = "stats-header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Wochenübersicht",
                        fontSize = if (isIos) 32.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isIos) (-0.7).sp else (-0.3).sp,
                        color = GlassColors.InkPrimary,
                    )
                    Text(
                        text = "${week.formattedRange()} · ${store.totalWeeklyCheckIns()}× gesamt",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = GlassColors.InkSecondary,
                    )
                }
            }

            // Mon-Sun Bar Chart Card
            item(key = "weekly-bars") {
                LiquidGlassCard(
                    platformStyle = platformStyle,
                    accentTint = primaryTint,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Klicks pro Tag (Mo – So)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassColors.InkPrimary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            dailyTotals.forEach { (dayInfo, count) ->
                                val barFraction = if (count == 0) 0.10f else (count.toFloat() / maxDayCount.toFloat()).coerceIn(0.22f, 1f)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = if (count > 0) "${count}×" else "–",
                                        fontSize = 12.sp,
                                        fontWeight = if (dayInfo.isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (count > 0) primaryTint else GlassColors.InkMuted,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier.height(110.dp),
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(26.dp)
                                                .height((106f * barFraction).dp)
                                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                                                .background(
                                                    if (count > 0) {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color(0xFF60A5FA),
                                                                primaryTint,
                                                            )
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.White.copy(alpha = 0.65f),
                                                                Color.White.copy(alpha = 0.35f),
                                                            )
                                                        )
                                                    }
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (dayInfo.isToday) Color.White else Color.White.copy(alpha = 0.78f),
                                                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                                                ),
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = dayInfo.weekday.shortLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (dayInfo.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (dayInfo.isToday) primaryTint else GlassColors.InkSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Per-Habit Weekly Breakdown Card
            item(key = "habit-ranking") {
                LiquidGlassCard(
                    platformStyle = platformStyle,
                    accentTint = primaryTint,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Routinen diese Woche",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassColors.InkPrimary,
                        )

                        if (sortedHabits.isEmpty()) {
                            Text(
                                text = "Lege zuerst eine Routine an, um deine Wochenstatistik zu sehen.",
                                fontSize = 14.sp,
                                color = GlassColors.InkSecondary,
                            )
                        } else {
                            sortedHabits.forEach { habit ->
                                val count = habit.weeklyCount(week)
                                val palette = habit.accent.palette()
                                val ratio = (count.toFloat() / maxHabitCount.toFloat()).coerceIn(0f, 1f)

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(text = habit.emoji, fontSize = 18.sp)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = habit.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = GlassColors.InkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(palette.primary.copy(alpha = 0.14f))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            ) {
                                                Text(
                                                    text = "${count}×",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.deepText,
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.6f))
                                                    .border(0.8.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                                                    .clickable { store.deleteHabit(habit.id) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "✕",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GlassColors.InkMuted,
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.55f)),
                                    ) {
                                        if (count > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio.coerceAtLeast(0.06f))
                                                    .height(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(palette.softGlow, palette.primary)
                                                        )
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        LiquidGlassBottomNavigation(
            platformStyle = platformStyle,
            activeDestination = AppDestination.WEEKLY_STATS,
            onSelectRoutines = onSelectRoutines,
            onSelectStats = {},
            onAddClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        )
    }
}
