package org.example.project.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.project.component.HomeComponent
import org.example.project.model.HomeTab
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(component: HomeComponent) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                navigationIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = component.tab == HomeTab.NEWS, onClick = { component.setTab(HomeTab.NEWS) },
                    icon = { Icon(Icons.Default.Home, null) }, label = { Text(stringResource(Res.string.tab_news)) })
                NavigationBarItem(selected = component.tab == HomeTab.APPLICANT, onClick = { component.setTab(HomeTab.APPLICANT) },
                    icon = { Icon(Icons.Default.School, null) }, label = { Text(stringResource(Res.string.tab_applicant)) })
                NavigationBarItem(selected = component.tab == HomeTab.STUDENT, onClick = { component.setTab(HomeTab.STUDENT) },
                    icon = { Icon(Icons.Default.Groups, null) }, label = { Text(stringResource(Res.string.tab_student)) })
                NavigationBarItem(selected = component.tab == HomeTab.GRADUATE, onClick = { component.setTab(HomeTab.GRADUATE) },
                    icon = { Icon(Icons.Default.Work, null) }, label = { Text(stringResource(Res.string.tab_graduate)) })
                NavigationBarItem(selected = component.tab == HomeTab.TEACHER, onClick = { component.setTab(HomeTab.TEACHER) },
                    icon = { Icon(Icons.Default.Person, null) }, label = { Text(stringResource(Res.string.tab_teacher)) })
                NavigationBarItem(selected = component.tab == HomeTab.CONTACTS, onClick = { component.setTab(HomeTab.CONTACTS) },
                    icon = { Icon(Icons.Default.ContactPhone, null) }, label = { Text(stringResource(Res.string.tab_contacts)) })
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (component.tab) {
                HomeTab.NEWS -> NewsSection(component)
                HomeTab.APPLICANT -> ApplicantSection()
                HomeTab.STUDENT -> StudentSection(component)
                HomeTab.GRADUATE -> GraduateSection()
                HomeTab.TEACHER -> TeacherSection(component)
                HomeTab.CONTACTS -> ContactsSection(component)
            }
        }
    }
}