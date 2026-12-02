package org.moody.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.moody.project.habit.CurrentWeek
import org.moody.project.habit.Habit
import org.moody.project.habit.HabitAccent

private val EmojiChoices = listOf("✨", "🧘", "💧", "📖", "🏃", "🌿", "🌙", "💪")
private val QuickSuggestions = listOf("Dehnen", "Journaling", "Kein Zucker", "30 Min. Sport")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddHabitScreen(
    week: CurrentWeek,
    platformStyle: PlatformStyle,
    onDismiss: () -> Unit,
    onSave: (title: String, emoji: String, accent: HabitAccent) -> Unit,
    initialTitle: String = "",
    modifier: Modifier = Modifier,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var selectedEmoji by remember { mutableStateOf("✨") }
    var selectedAccent by remember { mutableStateOf(HabitAccent.OCEAN) }

    val isIos = platformStyle == PlatformStyle.IOS
    val palette = selectedAccent.palette()
    val canSave = title.trim().isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidGlassPill(
                platformStyle = platformStyle,
                onClick = onDismiss,
            ) {
                Text(
                    text = if (isIos) "Abbrechen" else "← Zurück",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassColors.InkSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }

            Text(
                text = "Neue Routine",
                fontSize = if (isIos) 20.sp else 19.sp,
                fontWeight = FontWeight.Bold,
                color = GlassColors.InkPrimary,
            )

            Spacer(Modifier.size(72.dp, 1.dp))
        }

        // Live Preview Card
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "VORSCHAU",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                color = GlassColors.InkMuted,
                modifier = Modifier.padding(start = 6.dp),
            )
            HabitCard(
                habit = Habit(
                    id = "preview",
                    title = title.ifBlank { "Meine neue Routine" },
                    emoji = selectedEmoji,
                    accent = selectedAccent,
                    completionsByDay = mapOf(week.todayEpochDay to 1),
                ),
                week = week,
                platformStyle = platformStyle,
                onToggleDay = {},
                onIncrementToday = {},
            )
        }

        // Title Input Card
        LiquidGlassCard(
            platformStyle = platformStyle,
            accentTint = palette.primary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Titel der Routine",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlassColors.InkPrimary,
                )

                val inputShape = RoundedCornerShape(if (isIos) 16.dp else 14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(inputShape)
                        .background(Color.White.copy(alpha = 0.74f))
                        .border(1.1.dp, palette.primary.copy(alpha = 0.35f), inputShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    if (title.isEmpty()) {
                        Text(
                            text = "z. B. Morgen-Meditation, Lesen ...",
                            fontSize = 16.sp,
                            color = GlassColors.InkMuted,
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = GlassColors.InkPrimary,
                        ),
                        cursorBrush = SolidColor(palette.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_title_input"),
                    )
                }

                // Quick Suggestions
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickSuggestions.forEach { suggestion ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                                .clickable { title = suggestion }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "+ $suggestion",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GlassColors.InkSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Emoji & Accent Picker Card
        LiquidGlassCard(
            platformStyle = platformStyle,
            accentTint = palette.primary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Symbol",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlassColors.InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    EmojiChoices.forEach { emoji ->
                        val isSelected = emoji == selectedEmoji
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) palette.primary.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) palette.primary else Color.White.copy(alpha = 0.85f),
                                    shape = CircleShape,
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }

                Text(
                    text = "Glas-Akzentfarbe",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlassColors.InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HabitAccent.entries.forEach { accent ->
                        val p = accent.palette()
                        val isSelected = accent == selectedAccent
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(p.softGlow, p.primary)
                                    )
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) GlassColors.InkPrimary else Color.White.copy(alpha = 0.85f),
                                    shape = CircleShape,
                                )
                                .clickable { selectedAccent = accent },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Text(
                                    text = "✓",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Save CTA
        LiquidGlassPill(
            platformStyle = platformStyle,
            tint = if (canSave) palette.primary else Color(0xFF94A3B8),
            selected = true,
            shape = if (isIos) CircleShape else RoundedCornerShape(18.dp),
            onClick = if (canSave) {
                { onSave(title.trim(), selectedEmoji, selectedAccent) }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("save_habit_button"),
        ) {
            Text(
                text = "Routine speichern",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}
