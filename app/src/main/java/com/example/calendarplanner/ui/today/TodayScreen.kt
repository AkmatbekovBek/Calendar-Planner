package com.example.calendarplanner.ui.today

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendarplanner.R
import com.example.calendarplanner.data.Event
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayScreen(events: List<Event>) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredEvents = if (searchQuery.isEmpty()) {
        events
    } else {
        events.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.description?.contains(searchQuery, ignoreCase = true) == true
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        TodayHeader()
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_by_title_or_description)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (filteredEvents.isNotEmpty()) {
                item {
                    NextEventCard(filteredEvents.first())
                    Spacer(modifier = Modifier.height(24.dp))
                }
                item {
                    Text(stringResource(R.string.coming_up), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                }
                items(filteredEvents.drop(1)) {
                    EventItem(it)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(64.dp))
                    Text(stringResource(R.string.no_events_found), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.try_a_different_search_query), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayHeader() {
    val formatter = DateTimeFormatter.ofPattern("E, MMM d")
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.today).uppercase(), style = MaterialTheme.typography.labelMedium)
        Text(LocalDateTime.now().format(formatter), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NextEventCard(event: Event) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.next_event), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(event.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${event.start.format(DateTimeFormatter.ofPattern("hh:mm a"))} - ${event.end.format(DateTimeFormatter.ofPattern("hh:mm a"))}", style = MaterialTheme.typography.bodyMedium)
            }
            event.location?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                     Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                     Spacer(modifier = Modifier.width(4.dp))
                     Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EventItem(event: Event) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).background(event.category.color, shape = MaterialTheme.shapes.medium))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(event.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text("${event.start.format(DateTimeFormatter.ofPattern("hh:mm a"))} - ${event.end.format(DateTimeFormatter.ofPattern("hh:mm a"))}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}