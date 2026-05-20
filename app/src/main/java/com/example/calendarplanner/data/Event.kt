package com.example.calendarplanner.data

import androidx.compose.ui.graphics.Color
import com.example.calendarplanner.ui.theme.BabyBlue
import com.example.calendarplanner.ui.theme.RedOrange
import com.example.calendarplanner.ui.theme.Violet
import java.time.LocalDateTime

data class Event(
    val id: Int,
    val title: String,
    val description: String? = null,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val location: String? = null,
    val category: EventCategory = EventCategory.PERSONAL,
    val reminder: Reminder = Reminder.NONE,
    val repeat: RepeatFrequency = RepeatFrequency.NEVER
)


enum class EventCategory(val color: Color) {
    WORK(RedOrange),
    PERSONAL(BabyBlue),
    GYM(Violet)
}

enum class Reminder(val minutes: Long) {
    NONE(0),
    TEN_MINUTES(10),
    THIRTY_MINUTES(30),
    ONE_HOUR(60),
    ONE_DAY(1440) // 24 * 60
}

enum class RepeatFrequency {
    NEVER,
    DAILY,
    WEEKLY,
    MONTHLY
}
