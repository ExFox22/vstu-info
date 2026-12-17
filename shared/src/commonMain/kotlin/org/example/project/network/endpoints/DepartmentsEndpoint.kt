package org.example.project.network.endpoints

import io.ktor.resources.Resource
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import org.example.project.model.Department
import org.example.project.network.APIEndpoint
import org.example.project.network.CalledWith
import org.example.project.network.Method

@Resource("/departments.json")
@CalledWith(Method.GET)
data class DepartmentsEndpoint(
    @SerialName("q") val query: String = "",
) : APIEndpoint<Unit, DepartmentsEndpoint.Response> {
    @Serializable
    @JsonIgnoreUnknownKeys
    @OptIn(ExperimentalSerializationApi::class)
    data class Response(val departments: List<Department>)
}