package org.example.project.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.component.CatalogComponent
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(component: CatalogComponent) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.catalog_title)) },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back_action))
                    }
                },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = component.searchQuery, onValueChange = component::onSearchQueryChange,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                label = { Text(stringResource(Res.string.catalog_query_label)) },
                trailingIcon = {
                    IconButton(onClick = { component.search() }) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(Res.string.search_action))
                    }
                }
            )
            LazyColumn(Modifier.fillMaxSize()) {
                when (val state = component.state) {
                    is CatalogComponent.CatalogState.Loading -> item { CircularProgressIndicator(Modifier.padding(16.dp)) }
                    is CatalogComponent.CatalogState.Error -> item {
                        Column(Modifier.padding(16.dp)) {
                            Text(stringResource(Res.string.network_error_message))
                            Button(onClick = { component.retry() }) { Text(stringResource(Res.string.retry_action)) }
                        }
                    }
                    is CatalogComponent.CatalogState.Success ->
                        if (component.visibleDepartments.isEmpty()) {
                            item { Text(stringResource(Res.string.catalog_empty_message), Modifier.padding(16.dp)) }
                        } else {
                            items(component.visibleDepartments) { dep ->
                                Card(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    ListItem(
                                        headlineContent = { Text(dep.name) },
                                        overlineContent = { Text(dep.head) },
                                        supportingContent = { Text("${dep.phone} · ${dep.email} · ${dep.room}") },
                                        trailingContent = {
                                            IconButton(onClick = { component.addToFavorites(dep) }) {
                                                Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_favorite_action))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                }
            }
        }
    }
}