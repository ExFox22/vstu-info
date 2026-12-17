package org.example.project.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.example.project.component.CommonDropDownMenuCallbacks
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@Composable
fun CommonDropDownMenu(
    callbacks: CommonDropDownMenuCallbacks,
    additionalItems: @Composable () -> Unit = {},
) {
    var openMenu by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { openMenu = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(Res.string.menu_action))
        }
        DropdownMenu(expanded = openMenu, onDismissRequest = { openMenu = false }) {
            additionalItems()
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.catalog_action)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                onClick = { callbacks.goToCatalog(); openMenu = false },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.settings_title)) },
                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                onClick = { callbacks.goToSettings(); openMenu = false },
            )
        }
    }
}