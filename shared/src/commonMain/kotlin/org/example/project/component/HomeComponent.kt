package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import org.example.project.model.*

interface HomeComponent {
    val news: List<News>
    val favorites: List<Department>
    val query: String
    val tab: HomeTab
    val studentSubTab: StudentSubTab
    val contactsSubTab: ContactsSubTab
    val studentSort: StudentScheduleSort
    val teacherSort: TeacherScheduleSort
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
    fun onQueryChange(value: String)
    fun removeFavorite(id: Int)
    fun openDetails(id: Int)
    fun setTab(value: HomeTab)
    fun setStudentSubTab(value: StudentSubTab)
    fun setContactsSubTab(value: ContactsSubTab)
    fun setStudentSort(value: StudentScheduleSort)
    fun setTeacherSort(value: TeacherScheduleSort)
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

    // приватные поля-состояния (их сеттеры не конфликтуют с методами ниже)
    private var tabState by mutableStateOf(HomeTab.NEWS)
    private var studentSubTabState by mutableStateOf(StudentSubTab.SCHEDULE)
    private var contactsSubTabState by mutableStateOf(ContactsSubTab.BUILDINGS)
    private var studentSortState by mutableStateOf(StudentScheduleSort.COURSE)
    private var teacherSortState by mutableStateOf(TeacherScheduleSort.AREA)

    override val tab: HomeTab get() = tabState
    override val studentSubTab: StudentSubTab get() = studentSubTabState
    override val contactsSubTab: ContactsSubTab get() = contactsSubTabState
    override val studentSort: StudentScheduleSort get() = studentSortState
    override val teacherSort: TeacherScheduleSort get() = teacherSortState

    override fun onQueryChange(value: String) { query = value }
    override fun removeFavorite(id: Int) { sharedFavorites.removeAll { it.id == id } }
    override fun openDetails(id: Int) = onOpenDetails(id)
    override fun setTab(value: HomeTab) { tabState = value }
    override fun setStudentSubTab(value: StudentSubTab) { studentSubTabState = value }
    override fun setContactsSubTab(value: ContactsSubTab) { contactsSubTabState = value }
    override fun setStudentSort(value: StudentScheduleSort) { studentSortState = value }
    override fun setTeacherSort(value: TeacherScheduleSort) { teacherSortState = value }
}