package com.example.calendarplanner.ui.event

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendarplanner.R
import com.example.calendarplanner.data.Event
import com.example.calendarplanner.data.EventCategory
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(onBack: () -> Unit, onSave: (Event) -> Unit) {
    var title by remember { mutableStateOf("") }
    var isAllDay by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var startTime by remember { mutableStateOf(LocalTime.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now()) }
    var endTime by remember { mutableStateOf(LocalTime.now().plusHours(1)) }
    var category by remember { mutableStateOf(EventCategory.PERSONAL) }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val context = LocalContext.current

    val isEndTimeBeforeStartTime = remember(startDate, startTime, endDate, endTime) {
        startDate.isAfter(endDate) || (startDate.isEqual(endDate) && startTime.isAfter(endTime))
    }

    val isSaveEnabled = title.isNotBlank() && !isEndTimeBeforeStartTime

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.new_event)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val newEvent = Event(
                            id = Random.nextInt(),
                            title = title,
                            description = description,
                            start = LocalDateTime.of(startDate, startTime),
                            end = LocalDateTime.of(endDate, endTime),
                            category = category,
                            location = location
                        )
                        onSave(newEvent)
                    }, enabled = isSaveEnabled) {
                        Text(stringResource(R.string.save))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.add_title)) },
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(stringResource(R.string.all_day), modifier = Modifier.weight(1f))
                    Switch(checked = isAllDay, onCheckedChange = { isAllDay = it })
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                DateRow(stringResource(R.string.starts), startDate, startTime, isAllDay, context) { date, time ->
                    startDate = date
                    startTime = time
                }
                Spacer(modifier = Modifier.height(16.dp))
                DateRow(stringResource(R.string.ends), endDate, endTime, isAllDay, context) { date, time ->
                    endDate = date
                    endTime = time
                }
                if (isEndTimeBeforeStartTime) {
                    Text(stringResource(R.string.end_time_error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                     Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(20.dp))
                     Spacer(modifier = Modifier.padding(8.dp))
                     OutlinedTextField(value = location, onValueChange = { location = it}, placeholder = { Text(stringResource(R.string.add_location)) })
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                
                OutlinedTextField(value = description, onValueChange = { description = it }, placeholder = { Text(stringResource(R.string.add_description)) })

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.category), modifier = Modifier.weight(1f))
                    EventCategory.values().forEach { cat ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(cat.color)
                                .clickable { category = cat }
                        ) {
                            if (category == cat) {
                                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
                            }
                        }
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(20.dp))
                     Spacer(modifier = Modifier.padding(8.dp))
                     Text(stringResource(R.string.reminder))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                 Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                     Spacer(modifier = Modifier.padding(8.dp))
                     Text(stringResource(R.string.repeat))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DateRow(
    label: String,
    date: LocalDate,
    time: LocalTime,
    isAllDay: Boolean,
    context: Context,
    onDateTimeChanged: (LocalDate, LocalTime) -> Unit
) {
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    val dateFormatter = DateTimeFormatter.ofPattern("E, MMM d")

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, modifier = Modifier.width(60.dp))
        Text(
            text = date.format(dateFormatter),
            modifier = Modifier.clickable { showDatePicker(context, date) { onDateTimeChanged(it, time) } }
        )
        Spacer(modifier = Modifier.weight(1f))
        if (!isAllDay) {
            Text(
                text = time.format(timeFormatter),
                modifier = Modifier.clickable { showTimePicker(context, time) { onDateTimeChanged(date, it) } }
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun showDatePicker(context: Context, initialDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
        },
        initialDate.year,
        initialDate.monthValue - 1,
        initialDate.dayOfMonth
    ).show()
}

@RequiresApi(Build.VERSION_CODES.O)
fun showTimePicker(context: Context, initialTime: LocalTime, onTimeSelected: (LocalTime) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute ->
            onTimeSelected(LocalTime.of(hour, minute))
        },
        initialTime.hour,
        initialTime.minute,
        false
    ).show()
}