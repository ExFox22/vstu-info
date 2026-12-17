package org.example.project.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.component.DetailsComponent
import org.example.project.preferences.LocalPreferences
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(component: DetailsComponent) {
    val prefs = LocalPreferences.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.details_title)) },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back_action))
                    }
                },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            val news = component.news
            if (news == null) {
                Text(stringResource(Res.string.news_empty))
            } else {
                Text(news.category, style = MaterialTheme.typography.bodySmall)
                Text(news.title, style = MaterialTheme.typography.headlineSmall)
                if (prefs.showDates) Text(news.date, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(news.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}