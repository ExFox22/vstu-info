package org.example.project.model

import kotlinx.serialization.Serializable

@Serializable
data class Department(
    val id: Int,
    val name: String,
    val head: String,
    val phone: String,
    val email: String,
    val room: String,
)