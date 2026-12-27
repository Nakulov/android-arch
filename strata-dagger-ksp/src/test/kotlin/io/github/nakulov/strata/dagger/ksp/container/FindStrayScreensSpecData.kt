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

// Без StrataAppModule в modules: к ошибке стека не добавляются ошибки Dagger.
const val STRAY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent
"""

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

fun makeStrayScreen(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Экран ItemRoute объявлен в MainStack, а его контейнер с SearchViewModel — в FilterStack: " +
            "укажи один стек",
    )
}
