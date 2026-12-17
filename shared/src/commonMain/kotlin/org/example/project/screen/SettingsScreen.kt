package org.example.project.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.example.project.component.SettingsComponent
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.SortField
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(component: SettingsComponent) {
    val prefs = LocalPreferences.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back_action))
                    }
                },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item {
                ListItem(
                    leadingContent = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                    modifier = Modifier.clickable { showThemeDialog = true },
                    headlineContent = { Text(stringResource(Res.string.settings_theme_title)) },
                    supportingContent = {
                        Text(when (prefs.useDarkTheme) {
                            true -> stringResource(Res.string.settings_theme_dark)
                            false -> stringResource(Res.string.settings_theme_light)
                            null -> stringResource(Res.string.settings_theme_system)
                        })
                    }
                )
            }
            item {
                ListItem(
                    modifier = Modifier.clickable { showSortDialog = true },
                    headlineContent = { Text(stringResource(Res.string.settings_sort_title)) },
                    supportingContent = {
                        Text(when (prefs.sortField) {
                            SortField.DATE -> stringResource(Res.string.settings_sort_date)
                            SortField.TITLE -> stringResource(Res.string.settings_sort_title_opt)
                            SortField.CATEGORY -> stringResource(Res.string.settings_sort_category)
                        })
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = { Text(stringResource(Res.string.settings_show_dates)) },
                    trailingContent = {
                        Switch(checked = prefs.showDates, onCheckedChange = { component.updatePreferences { copy(showDates = it) } })
                    }
                )
            }
            item { Text(stringResource(Res.string.platform_label, component.platformName), Modifier.padding(16.dp)) }
        }
    }

    if (showThemeDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_theme_title),
            options = listOf(
                null to stringResource(Res.string.settings_theme_system),
                false to stringResource(Res.string.settings_theme_light),
                true to stringResource(Res.string.settings_theme_dark),
            ),
            current = prefs.useDarkTheme,
            onDismiss = { showThemeDialog = false },
            onConfirm = { component.updatePreferences { copy(useDarkTheme = it) }; showThemeDialog = false },
        )
    }
    if (showSortDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_sort_title),
            options = listOf(
                SortField.DATE to stringResource(Res.string.settings_sort_date),
                SortField.TITLE to stringResource(Res.string.settings_sort_title_opt),
                SortField.CATEGORY to stringResource(Res.string.settings_sort_category),
            ),
            current = prefs.sortField,
            onDismiss = { showSortDialog = false },
            onConfirm = { component.updatePreferences { copy(sortField = it) }; showSortDialog = false },
        )
    }
}

@Composable
private fun <T> ChoiceDialog(title: String, options: List<Pair<T, String>>, current: T, onDismiss: () -> Unit, onConfirm: (T) -> Unit) {
    var selected by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { (value, label) ->
                    Row(
                        Modifier.selectable(selected = selected == value, onClick = { selected = value }, role = Role.RadioButton).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == value, onClick = null, modifier = Modifier.minimumInteractiveComponentSize())
                        Text(label)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(selected) }) { Text(stringResource(Res.string.settings_theme_set)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.close_action)) } },
    )
}