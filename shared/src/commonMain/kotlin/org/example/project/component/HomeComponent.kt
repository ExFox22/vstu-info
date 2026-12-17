package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import org.example.project.model.Department
import org.example.project.model.News

interface HomeComponent {
    val news: List<News>
    val favorites: List<Department>
    val query: String
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
    fun onQueryChange(value: String)
    fun removeFavorite(id: Int)
    fun openDetails(id: Int)
}

class HomeComponentImpl(
    private val sharedNews: MutableList<News>,
    private val sharedFavorites: MutableList<Department>,
    private val onOpenDetails: (Int) -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : HomeComponent, ComponentContext by componentContext {
    override val news: List<News> get() = sharedNews
    override val favorites: List<Department> get() = sharedFavorites
    override var query by mutableStateOf("")
        private set
    override fun onQueryChange(value: String) { query = value }
    override fun removeFavorite(id: Int) { sharedFavorites.removeAll { it.id == id } }
    override fun openDetails(id: Int) = onOpenDetails(id)
}