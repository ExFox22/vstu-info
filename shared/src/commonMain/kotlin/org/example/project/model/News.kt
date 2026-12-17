package org.example.project.model

import kotlinx.serialization.Serializable

@Serializable
data class News(
    val id: Int,
    val title: String,
    val category: String,
    val date: String,
    val body: String,
)