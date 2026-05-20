package com.example.calendarplanner

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.calendarplanner.data.Event
import com.example.calendarplanner.data.EventCategory
import com.example.calendarplanner.ui.calendar.CalendarScreen
import com.example.calendarplanner.ui.event.CreateEventScreen
import com.example.calendarplanner.ui.settings.SettingsScreen
import com.example.calendarplanner.ui.theme.CalendarPlannerTheme
import com.example.calendarplanner.ui.today.EventItem
import com.example.calendarplanner.ui.today.TodayScreen
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

sealed class Screen(val route: String, val label: Int? = null, val icon: ImageVector? = null) {
    object Today : Screen("today", R.string.today, Icons.Default.Home)
    object Calendar : Screen("calendar", R.string.calendar, Icons.Default.DateRange)
    object Tasks : Screen("tasks", R.string.tasks, Icons.AutoMirrored.Filled.List)
    object Settings : Screen("settings", R.string.settings, Icons.Default.Settings)
    object CreateEvent : Screen("create_event")
}

val bottomBarItems = listOf(
    Screen.Today,
    Screen.Calendar,
    Screen.Tasks,
    Screen.Settings
)

@RequiresApi(Build.VERSION_CODES.O)
val dummyEvents = mutableStateListOf(
    Event(1, "Product Strategy Review", "Room 304 / Zoom Link", LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(2), category = EventCategory.WORK),
    Event(2, "Lunch with Client", "Bistro 42", LocalDateTime.now().plusDays(1).plusHours(3), LocalDateTime.now().plusDays(1).plusHours(4), category = EventCategory.PERSONAL),
    Event(3, "Design Sprint", "Conference Room B", LocalDateTime.now().plusDays(1).plusHours(5), LocalDateTime.now().plusDays(1).plusHours(6), category = EventCategory.WORK),
    Event(4, "Wrap-up Sync", "Online", LocalDateTime.now().plusDays(2).plusHours(7), LocalDateTime.now().plusDays(2).plusHours(7).plusMinutes(30), category = EventCategory.GYM)
)

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isSystemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(isSystemDark) }
            CalendarPlannerTheme(darkTheme = isDarkTheme) {
                MainScreen(isDarkTheme = isDarkTheme, onThemeChange = { isDarkTheme = it })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    val navController = rememberNavController()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.CreateEvent.route) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_event))
            }
        },
        bottomBar = {
            NavigationBar {
                val currentRoute = currentRoute(navController)
                bottomBarItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon!!, contentDescription = null) },
                        label = { Text(stringResource(screen.label!!)) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route)
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController, startDestination = Screen.Today.route) {
                composable(Screen.Today.route) { TodayScreen(dummyEvents) }
                composable(Screen.Calendar.route) { CalendarScreen(dummyEvents) }
                composable(Screen.Tasks.route) { TasksScreen(dummyEvents) { event -> dummyEvents.remove(event) } }
                composable(Screen.Settings.route) { SettingsScreen(onBack = { navController.popBackStack() }, isDarkTheme = isDarkTheme, onThemeChange = onThemeChange) }
                composable(Screen.CreateEvent.route) {
                    CreateEventScreen(
                        onBack = { navController.popBackStack() },
                        onSave = {
                            dummyEvents.add(it)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun currentRoute(navController: NavController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(events: List<Event>, onDelete: (Event) -> Unit) {
    val groupedEvents = events.sortedBy { it.start }.groupBy { it.start.toLocalDate() }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        groupedEvents.forEach { (date, eventsOnDay) ->
            stickyHeader {
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("E, MMM d, yyyy")),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 8.dp)
                )
            }
            items(eventsOnDay, key = { it.id }) { event ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = {
                        if (it == SwipeToDismissBoxValue.EndToStart) {
                            onDelete(event)
                            true
                        } else {
                            false
                        }
                    },
                    positionalThreshold = { it * .25f }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        val color = when (dismissState.targetValue) {
                            SwipeToDismissBoxValue.EndToStart -> Color.Red
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color)
                                .padding(horizontal = 20.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color.White,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            )
                        }
                    }
                ) {
                    EventItem(event)
                }
            }
        }
    }
}