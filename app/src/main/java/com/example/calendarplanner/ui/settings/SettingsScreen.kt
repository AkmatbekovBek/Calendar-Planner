package com.example.calendarplanner.ui.settings

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.calendarplanner.R
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showTimeFormatDialog by remember { mutableStateOf(false) }
    var showDayOfWeekDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val currentLanguage = remember {
        when (context.resources.configuration.locales[0].language) {
            "ru" -> "Русский"
            "ky" -> "Кыргызча"
            else -> "English"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(stringResource(id = R.string.preferences).uppercase(), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.padding(8.dp))
            SettingItem(title = stringResource(R.string.time_format), value = "24h") { showTimeFormatDialog = true }
            SettingItem(title = stringResource(R.string.first_day_of_week), value = "Monday") { showDayOfWeekDialog = true }
            SettingItem(title = stringResource(R.string.language), value = currentLanguage) { showLanguageDialog = true }

            Spacer(modifier = Modifier.padding(16.dp))

            Text(stringResource(id = R.string.notifications).uppercase(), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.padding(8.dp))
            SettingItemWithSwitch(title = stringResource(R.string.allow_notifications), checked = notificationsEnabled) { notificationsEnabled = it }

            Spacer(modifier = Modifier.padding(16.dp))

            Text(stringResource(id = R.string.appearance).uppercase(), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.padding(8.dp))
            SettingItemWithSwitch(title = stringResource(R.string.dark_mode), checked = isDarkTheme, onCheckedChange = onThemeChange)
        }
    }

    if (showTimeFormatDialog) {
        OptionsDialog(
            title = stringResource(R.string.time_format),
            options = listOf("12-hour", "24-hour"),
            onDismiss = { showTimeFormatDialog = false },
            onSelect = { /* TODO: Handle selection */ }
        )
    }

    if (showDayOfWeekDialog) {
        OptionsDialog(
            title = stringResource(R.string.first_day_of_week),
            options = listOf("Sunday", "Monday"),
            onDismiss = { showDayOfWeekDialog = false },
            onSelect = { /* TODO: Handle selection */ }
        )
    }

    if (showLanguageDialog) {
        OptionsDialog(
            title = stringResource(R.string.language),
            options = listOf("English", "Русский", "Кыргызча"),
            onDismiss = { showLanguageDialog = false },
            onSelect = { language ->
                val locale = when (language) {
                    "Русский" -> "ru"
                    "Кыргызча" -> "ky"
                    else -> "en"
                }
                setLocale(context, locale)
                (context as? Activity)?.recreate()
            }
        )
    }
}

fun setLocale(context: Context, languageCode: String) {
    val locale = Locale(languageCode)
    Locale.setDefault(locale)
    val resources = context.resources
    val config = resources.configuration
    config.setLocale(locale)
    resources.updateConfiguration(config, resources.displayMetrics)
}


@Composable
fun SettingItem(title: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Text(value)
    }
}

@Composable
fun SettingItemWithSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun OptionsDialog(title: String, options: List<String>, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Text(option, modifier = Modifier.clickable { onSelect(option); onDismiss() }.fillMaxWidth().padding(12.dp))
                }
            }
        },
        confirmButton = { }
    )
}