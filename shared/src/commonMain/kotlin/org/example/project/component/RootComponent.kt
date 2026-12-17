package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.*
import com.arkivanov.decompose.value.Value
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.project.Platform
import org.example.project.model.Department
import org.example.project.model.News
import org.example.project.preferences.Preferences
import org.example.project.preferences.createDataStore

interface RootComponent {
    val childStack: Value<ChildStack<Config, Child>>
    val dataStore: DataStore<Preferences>
    sealed interface Child {
        class Home(val component: HomeComponent) : Child
        class Details(val component: DetailsComponent) : Child
        class Catalog(val component: CatalogComponent) : Child
        class Settings(val component: SettingsComponent) : Child
    }
}

@Serializable
sealed interface Config {
    @Serializable data object Home : Config
    @Serializable data class Details(val newsId: Int) : Config
    @Serializable data object Catalog : Config
    @Serializable data object Settings : Config
}

class RootComponentImpl(
    private val platform: Platform,
    override val dataStore: DataStore<Preferences> = Companion.dataStore,
    componentContext: ComponentContext,
) : RootComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()
    private val news = mutableStateListOf<News>()
    private val favorites = mutableStateListOf<Department>()

    private val commonDropDownMenuCallbacks = object : CommonDropDownMenuCallbacks {
        override fun goToSettings() { navigation.navigate { if (Config.Settings in it) it else it + Config.Settings } }
        override fun goToCatalog() { navigation.navigate { if (Config.Catalog in it) it else it + Config.Catalog } }
    }

    override val childStack: Value<ChildStack<Config, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Home,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    init {
        stateKeeper.consume(KEY_STATE, StateHolder.serializer())?.let {
            news.addAll(it.news); favorites.addAll(it.favorites)
        }
        if (news.isEmpty()) {
            news.add(News(1, "Приём заявок на студенческую весну", "Объявления", "2026-05-12", "Приём заявок открыт до 20 мая. Подробности в студенческом совете."))
            news.add(News(2, "Изменение расписания сессии", "Расписание", "2026-05-10", "Экзамены переносятся на июнь. Новое расписание на сайте кафедры."))
            news.add(News(3, "День открытых дверей", "Мероприятия", "2026-04-25", "Приглашаем абитуриентов и родителей. Регистрация обязательна."))
            news.add(News(4, "Обновление фонда научной библиотеки", "Библиотека", "2026-04-18", "Поступили новые издания по программной инженерии и вычислительной технике."))
        }
        stateKeeper.register(KEY_STATE, StateHolder.serializer()) { StateHolder(news.toList(), favorites.toList()) }
    }

    private fun createChild(configuration: Config, context: ComponentContext): RootComponent.Child =
        when (configuration) {
            Config.Home -> RootComponent.Child.Home(
                HomeComponentImpl(
                    sharedNews = news, sharedFavorites = favorites,
                    onOpenDetails = { navigation.pushNew(Config.Details(it)) },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks, componentContext = context,
                )
            )
            is Config.Details -> RootComponent.Child.Details(
                DetailsComponentImpl(
                    newsId = configuration.newsId, sharedNews = news,
                    onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks, componentContext = context,
                )
            )
            Config.Catalog -> RootComponent.Child.Catalog(
                CatalogComponentImpl(
                    httpClient = Companion.httpClient,
                    onAddFavorite = { d -> if (favorites.none { it.id == d.id }) favorites.add(d) },
                    onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks, componentContext = context,
                )
            )
            Config.Settings -> RootComponent.Child.Settings(
                SettingsComponentImpl(
                    dataStore = dataStore, platform = platform, onGoBack = { navigation.pop() },
                    commonDropDownMenuCallbacks = commonDropDownMenuCallbacks, componentContext = context,
                )
            )
        }

    @Serializable
    private data class StateHolder(val news: List<News>, val favorites: List<Department>)

    private companion object {
        private const val KEY_STATE = "STATE"
        private val httpClient = HttpClient(CIO) {
            install(ContentNegotiation) { json(Json) }
            install(Resources)
            defaultRequest { url("https://raw.githubusercontent.com/ExFox22/vstu-info/main/data/") }
        }
        private val dataStore by lazy { createDataStore() }
    }
}