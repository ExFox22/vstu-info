package org.example.project.model

data class ScheduleEntry(
    val id: Int, val course: Int, val group: String, val subject: String,
    val area: String, val teacher: String, val room: String, val day: String, val time: String,
)
data class LibraryBook(val id: Int, val title: String, val author: String, val year: Int, val shelf: String)
data class ContactPerson(val id: Int, val name: String, val position: String, val room: String, val phone: String)
data class Building(val id: Int, val name: String, val address: String, val note: String)