package org.example.project.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.component.HomeComponent
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.SortField
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(component: HomeComponent) {
    val prefs = LocalPreferences.current
    val q = component.query.trim()
    val visibleNews = component.news
        .filter { it.title.contains(q, true) || it.category.contains(q, true) }
        .let { list ->
            when (prefs.sortField) {
                SortField.DATE -> list.sortedByDescending { it.date }
                SortField.TITLE -> list.sortedBy { it.title }
                SortField.CATEGORY -> list.sortedBy { it.category }
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                navigationIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            if (component.favorites.isNotEmpty()) {
                item { Text(stringResource(Res.string.favorites_header), Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleMedium) }
                items(component.favorites) { dep ->
                    ListItem(
                        headlineContent = { Text(dep.name) },
                        supportingContent = { Text(dep.phone) },
                        trailingContent = {
                            IconButton(onClick = { component.removeFavorite(dep.id) }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.remove_favorite_action))
                            }
                        }
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = component.query, onValueChange = component::onQueryChange,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    label = { Text(stringResource(Res.string.search_label)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
            }
            if (visibleNews.isEmpty()) {
                item { Text(stringResource(Res.string.news_empty), Modifier.padding(16.dp)) }
            }
            items(visibleNews) { news ->
                ListItem(
                    modifier = Modifier.clickable { component.openDetails(news.id) },
                    overlineContent = { Text(news.category) },
                    headlineContent = { Text(news.title) },
                    supportingContent = { if (prefs.showDates) Text(news.date) }
                )
            }
        }
    }
}