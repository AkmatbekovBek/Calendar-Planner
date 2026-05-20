package com.example.calendarplanner.ui.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendarplanner.R
import com.example.calendarplanner.data.Event
import com.example.calendarplanner.ui.today.EventItem
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen(events: List<Event>) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedView by remember { mutableStateOf(0) } // 0 for Month, 1 for Week, 2 for Day
    val views = listOf(R.string.month, R.string.week, R.string.day) // Use string resources

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedView) {
            views.forEachIndexed { index, titleRes ->
                Tab(
                    selected = index == selectedView,
                    onClick = { selectedView = index },
                    text = { Text(text = stringResource(titleRes)) }
                )
            }
        }

        MonthlyCalendar(selectedDate) { selectedDate = it }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
            val eventsForDay = events.filter { it.start.toLocalDate() == selectedDate }
            if (eventsForDay.isNotEmpty()) {
                items(eventsForDay) {
                    EventItem(it)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                item {
                    Text(stringResource(R.string.no_events_for_this_day), modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MonthlyCalendar(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val currentMonth = YearMonth.now()
    val startMonth = currentMonth.minusMonths(100)
    val endMonth = currentMonth.plusMonths(100)
    val firstDayOfWeek = firstDayOfWeekFromLocale()
    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = firstDayOfWeek
    )

    Column {
        HorizontalCalendar(
            state = state,
            dayContent = { day ->
                Day(day, selected = selectedDate == day.date, onDateSelected)
            },
            monthHeader = { month ->
                MonthHeader(month.yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()), month.yearMonth.year.toString())
            }
        )
    }
}

@Composable
fun Day(day: CalendarDay, selected: Boolean, onDateSelected: (LocalDate) -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f) // This is important for square sizing
            .padding(4.dp)
            .clip(MaterialTheme.shapes.small)
            .background(color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .clickable { onDateSelected(day.date) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MonthHeader(month: String, year: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = "$month $year", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
