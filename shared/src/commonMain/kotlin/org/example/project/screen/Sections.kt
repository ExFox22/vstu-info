package org.example.project.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.component.HomeComponent
import org.example.project.data.VstuData
import org.example.project.model.*
import org.example.project.preferences.LocalPreferences
import kotlinproject.shared.generated.resources.*   // ← ваш пакет Res из ЛР 3 // ← ваш пакет Res
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close

@Composable private fun Header(text: String) =
    Text(text, Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp), style = MaterialTheme.typography.titleMedium)

@Composable private fun SubHeader(text: String) =
    Text(text, Modifier.padding(16.dp, 8.dp, 16.dp, 4.dp), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

@Composable private fun Bullet(text: String) =
    Text("•  $text", Modifier.padding(16.dp, 2.dp), style = MaterialTheme.typography.bodyMedium)

@Composable
fun NewsSection(component: HomeComponent) {
    val prefs = LocalPreferences.current
    val q = component.query.trim()
    val visible = component.news
        .filter { it.title.contains(q, true) || it.category.contains(q, true) }
        .let { l -> when (prefs.sortField) {
            org.example.project.preferences.SortField.DATE -> l.sortedByDescending { it.date }
            org.example.project.preferences.SortField.TITLE -> l.sortedBy { it.title }
            org.example.project.preferences.SortField.CATEGORY -> l.sortedBy { it.category }
        } }
    LazyColumn(Modifier.fillMaxSize()) {
        if (component.favorites.isNotEmpty()) {
            item { Header(stringResource(Res.string.favorites_header)) }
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
                singleLine = true
            )
        }
        if (visible.isEmpty()) item { Text(stringResource(Res.string.news_empty), Modifier.padding(16.dp)) }
        items(visible) { news ->
            ListItem(
                modifier = Modifier.clickable { component.openDetails(news.id) },
                overlineContent = { Text(news.category) },
                headlineContent = { Text(news.title) },
                supportingContent = { if (prefs.showDates) Text(news.date) }
            )
        }
    }
}

@Composable
fun ApplicantSection() {
    LazyColumn(Modifier.fillMaxSize()) {
        item { Header(stringResource(Res.string.applicant_title)) }
        item { SubHeader(stringResource(Res.string.applicant_steps)) }
        items(VstuData.applicantSteps) { Bullet(it) }
        item { SubHeader(stringResource(Res.string.applicant_docs)) }
        items(VstuData.applicantDocs) { Bullet(it) }
        item { SubHeader(stringResource(Res.string.applicant_where)) }
        item { Text(VstuData.applicantWhere, Modifier.padding(16.dp, 2.dp), style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable private fun ScheduleCard(e: ScheduleEntry, student: Boolean) {
    Card(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
        ListItem(
            headlineContent = { Text(e.subject) },
            overlineContent = { Text(if (student) "Курс ${e.course} · ${e.group}" else e.area) },
            supportingContent = { Text("${e.day} ${e.time} · ${e.room} · ${e.teacher}") }
        )
    }
}

@Composable
fun StudentSection(component: HomeComponent) {
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = component.studentSubTab.ordinal) {
            Tab(selected = component.studentSubTab == StudentSubTab.SCHEDULE,
                onClick = { component.setStudentSubTab(StudentSubTab.SCHEDULE) },
                text = { Text(stringResource(Res.string.student_schedule)) })
            Tab(selected = component.studentSubTab == StudentSubTab.LIBRARY,
                onClick = { component.setStudentSubTab(StudentSubTab.LIBRARY) },
                text = { Text(stringResource(Res.string.student_library)) })
        }
        when (component.studentSubTab) {
            StudentSubTab.SCHEDULE -> {
                Row(Modifier.padding(8.dp)) {
                    FilterChip(selected = component.studentSort == StudentScheduleSort.COURSE,
                        onClick = { component.setStudentSort(StudentScheduleSort.COURSE) },
                        label = { Text(stringResource(Res.string.schedule_sort_course)) })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = component.studentSort == StudentScheduleSort.GROUP,
                        onClick = { component.setStudentSort(StudentScheduleSort.GROUP) },
                        label = { Text(stringResource(Res.string.schedule_sort_group)) })
                }
                val sorted = when (component.studentSort) {
                    StudentScheduleSort.COURSE -> VstuData.schedule.sortedBy { it.course }
                    StudentScheduleSort.GROUP -> VstuData.schedule.sortedBy { it.group }
                }
                LazyColumn(Modifier.weight(1f)) { items(sorted) { ScheduleCard(it, student = true) } }
            }
            StudentSubTab.LIBRARY -> {
                LazyColumn(Modifier.weight(1f)) {
                    item {
                        Card(Modifier.padding(8.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Text(stringResource(Res.string.library_location), style = MaterialTheme.typography.titleSmall)
                                Text(VstuData.libraryLocation, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item { SubHeader(stringResource(Res.string.library_books)) }
                    items(VstuData.books) { b ->
                        ListItem(headlineContent = { Text(b.title) }, supportingContent = { Text("${b.author}, ${b.year} · ${b.shelf}") })
                    }
                }
            }
        }
    }
}

@Composable
fun GraduateSection() {
    LazyColumn(Modifier.fillMaxSize()) {
        item { Header(stringResource(Res.string.graduate_title)) }
        item { SubHeader(stringResource(Res.string.graduate_employment)) }
        items(VstuData.graduateEmployment) { Bullet(it) }
        item { SubHeader(stringResource(Res.string.graduate_practice)) }
        items(VstuData.graduatePractice) { Bullet(it) }
    }
}

@Composable
fun TeacherSection(component: HomeComponent) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(8.dp)) {
            FilterChip(selected = component.teacherSort == TeacherScheduleSort.AREA,
                onClick = { component.setTeacherSort(TeacherScheduleSort.AREA) },
                label = { Text(stringResource(Res.string.teacher_sort_area)) })
            Spacer(Modifier.width(8.dp))
            FilterChip(selected = component.teacherSort == TeacherScheduleSort.SUBJECT,
                onClick = { component.setTeacherSort(TeacherScheduleSort.SUBJECT) },
                label = { Text(stringResource(Res.string.teacher_sort_subject)) })
        }
        val sorted = when (component.teacherSort) {
            TeacherScheduleSort.AREA -> VstuData.schedule.sortedBy { it.area }
            TeacherScheduleSort.SUBJECT -> VstuData.schedule.sortedBy { it.subject }
        }
        LazyColumn(Modifier.weight(1f)) { items(sorted) { ScheduleCard(it, student = false) } }
    }
}

@Composable private fun ContactRow(name: String, position: String, room: String, phone: String, header: Boolean) {
    val style = if (header) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall
    val weightMod = if (header) FontWeight.Bold else FontWeight.Normal
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Text(name, Modifier.weight(1.2f), style = style, fontWeight = weightMod)
        Text(position, Modifier.weight(1.2f), style = style, fontWeight = weightMod)
        Text(room, Modifier.weight(0.6f), style = style, fontWeight = weightMod)
        Text(phone, Modifier.weight(1.0f), style = style, fontWeight = weightMod)
    }
}

@Composable
fun ContactsSection(component: HomeComponent) {
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = component.contactsSubTab.ordinal) {
            Tab(selected = component.contactsSubTab == ContactsSubTab.BUILDINGS,
                onClick = { component.setContactsSubTab(ContactsSubTab.BUILDINGS) },
                text = { Text(stringResource(Res.string.contacts_buildings)) })
            Tab(selected = component.contactsSubTab == ContactsSubTab.PHONES,
                onClick = { component.setContactsSubTab(ContactsSubTab.PHONES) },
                text = { Text(stringResource(Res.string.contacts_phones)) })
        }
        when (component.contactsSubTab) {
            ContactsSubTab.BUILDINGS -> LazyColumn(Modifier.weight(1f)) {
                items(VstuData.buildings) { b ->
                    Card(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(b.name, style = MaterialTheme.typography.titleSmall)
                            Text(b.address, style = MaterialTheme.typography.bodyMedium)
                            Text(b.note, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            ContactsSubTab.PHONES -> LazyColumn(Modifier.weight(1f)) {
                item {
                    ContactRow(
                        stringResource(Res.string.table_name), stringResource(Res.string.table_position),
                        stringResource(Res.string.table_room), stringResource(Res.string.table_phone), header = true
                    )
                }
                items(VstuData.contacts) { c -> ContactRow(c.name, c.position, c.room, c.phone, header = false) }
            }
        }
    }
}