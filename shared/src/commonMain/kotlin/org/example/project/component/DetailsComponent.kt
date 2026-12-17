package org.example.project.component

import com.arkivanov.decompose.ComponentContext
import org.example.project.model.News

interface DetailsComponent {
    val newsId: Int
    val news: News?
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
    fun goBack()
}

class DetailsComponentImpl(
    override val newsId: Int,
    private val sharedNews: MutableList<News>,
    private val onGoBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : DetailsComponent, ComponentContext by componentContext {
    override val news: News? get() = sharedNews.firstOrNull { it.id == newsId }
    override fun goBack() = onGoBack()
}