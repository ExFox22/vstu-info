package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import com.arkivanov.essenty.lifecycle.doOnStart
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import org.example.project.model.Department
import org.example.project.network.endpoints.DepartmentsEndpoint
import org.example.project.network.requestEndpoint

interface CatalogComponent {
    val searchQuery: String
    val state: CatalogState
    val visibleDepartments: List<Department>
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
    fun onSearchQueryChange(value: String)
    fun search()
    fun retry()
    fun addToFavorites(department: Department)
    fun goBack()

    sealed interface CatalogState {
        data object Loading : CatalogState
        data class Success(val departments: List<Department>) : CatalogState
        data object Error : CatalogState
    }
}

class CatalogComponentImpl(
    private val httpClient: HttpClient,
    private val onAddFavorite: (Department) -> Unit,
    private val onGoBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : CatalogComponent, ComponentContext by componentContext {

    override var searchQuery by mutableStateOf("")
        private set
    override var state: CatalogComponent.CatalogState by mutableStateOf(CatalogComponent.CatalogState.Loading)
        private set

    override val visibleDepartments: List<Department>
        get() = (state as? CatalogComponent.CatalogState.Success)?.departments
            ?.filter { it.name.contains(searchQuery.trim(), true) || it.head.contains(searchQuery.trim(), true) }
            ?: emptyList()

    private val scope = coroutineScope()

    init {
        stateKeeper.register(KEY_STATE, ListSerializer(Department.serializer())) {
            (state as? CatalogComponent.CatalogState.Success)?.departments
        }
        stateKeeper.consume(KEY_STATE, ListSerializer(Department.serializer()))?.let {
            state = CatalogComponent.CatalogState.Success(it)
        }
        lifecycle.doOnStart {
            if (state !is CatalogComponent.CatalogState.Success) scope.launch { fetchInternal() }
        }
    }

    override fun onSearchQueryChange(value: String) { searchQuery = value }
    override fun search() { scope.launch { fetchInternal() } }
    override fun retry() { if (state is CatalogComponent.CatalogState.Error) scope.launch { fetchInternal() } }
    override fun addToFavorites(department: Department) = onAddFavorite(department)
    override fun goBack() = onGoBack()

    private suspend fun fetchInternal() {
        state = CatalogComponent.CatalogState.Loading
        state = httpClient
            .requestEndpoint(DepartmentsEndpoint(query = searchQuery.trim()))
            .map { CatalogComponent.CatalogState.Success(it.departments) }
            .recover { CatalogComponent.CatalogState.Error }
            .getOrThrow()
    }

    private companion object { private const val KEY_STATE = "CATALOG_STATE" }
}