package org.example.project

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.arkivanov.decompose.extensions.compose.stack.Children
import org.example.project.component.RootComponent
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.Preferences
import org.example.project.screen.CatalogScreen
import org.example.project.screen.DetailsScreen
import org.example.project.screen.HomeScreen
import org.example.project.screen.SettingsScreen

@Composable
fun App(component: RootComponent) {
    val preferences by component.dataStore.data.collectAsState(Preferences())
    CompositionLocalProvider(LocalPreferences provides preferences) {
        MaterialTheme(colorScheme = if (preferences.useDarkTheme ?: isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
            Children(component.childStack) {
                when (val child = it.instance) {
                    is RootComponent.Child.Home -> HomeScreen(child.component)
                    is RootComponent.Child.Details -> DetailsScreen(child.component)
                    is RootComponent.Child.Catalog -> CatalogScreen(child.component)
                    is RootComponent.Child.Settings -> SettingsScreen(child.component)
                }
            }
        }
    }
}