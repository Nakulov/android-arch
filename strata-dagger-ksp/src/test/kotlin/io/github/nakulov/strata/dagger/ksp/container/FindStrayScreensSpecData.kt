package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.CONTAINER_CODE
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.SEARCH_STACKS_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val STRAY_LIBRARY_CODE = """
package search

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.container.*
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.screen.*
import io.github.nakulov.strata.dagger.stack.*
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.*
import io.github.nakulov.strata.screen.view.*
import javax.inject.Inject

interface FilterStack : Stack
object HomeRoute : Route
object ItemRoute : Route
class ItemParams(val title: String)

@ScreenEntry(stack = FilterStack::class)
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()

@ScreenEntry
internal val itemEntry =
    createNestedScreenEntry<ItemRoute, SearchViewModel, ItemParams, SearchView, SearchViewModel>(
        paramsFunction = { _, _ -> ItemParams(title = "title") },
    )
$SEARCH_STACKS_CODE
$HOME_VIEW_CODE
$CONTAINER_CODE
$VIEW_MODEL_CODE"""

const val CONTAINER_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import search.*

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun getMainStack(): StackFactory<MainStack>
}

@ScreenEntry
internal val mainHomeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
"""

// Без StrataAppModule в modules, как BARE_APP_CODE: иначе добавилась бы ошибка Dagger о ненайденном модуле.
const val SORT_STACK_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import search.*

@StrataApp
@Component
interface AppComponent

interface SortStack : Stack

@ScreenEntry(stack = SortStack::class)
internal val sortHomeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
"""

// HomeViewModel без @Inject: иначе этот модуль потребовал бы объявить её экран у себя.
const val NESTED_LIBRARY_CODE = """
package search

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.container.*
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.*
import io.github.nakulov.strata.screen.view.*
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*

interface FilterStack : Stack
object HomeRoute : Route
object ItemRoute : Route
class ItemParams(val title: String)

object Home {
    class HomeViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
        features = emptyList(),
        eventClass = NoEvents::class,
    ) {
        override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
        override val actions: NoActions = NoActions
    }
}

@ScreenEntry
internal val itemEntry =
    createNestedScreenEntry<ItemRoute, Home.HomeViewModel, ItemParams, SearchView, SearchViewModel>(
        paramsFunction = { _, _ -> ItemParams(title = "title") },
    )
$SEARCH_STACKS_CODE
$HOME_VIEW_CODE
$VIEW_MODEL_CODE"""

// Контейнер — в приложении: имя его ViewModel из кода сравнивается с именем из указателя модуля.
const val NESTED_CONTAINER_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.*
import search.*

@StrataApp
@Component
interface AppComponent

@ScreenEntry(stack = FilterStack::class)
internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, Home.HomeViewModel>()
"""

fun makeStrayScreen(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Экран ItemRoute объявлен в MainStack, а его контейнер с SearchViewModel — в FilterStack: " +
            "укажи один стек",
    )
}

fun makeTwoStacksStrayScreen(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Экран ItemRoute объявлен в MainStack, а его контейнер с SearchViewModel — в SortStack, " +
            "FilterStack: укажи один стек",
    )
}

fun makeNestedStrayScreen(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:10: Экран ItemRoute объявлен в MainStack, а его контейнер с HomeViewModel — в FilterStack: " +
            "укажи один стек",
    )
}
