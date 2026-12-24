package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val PRIVATE_TEXT = "Объявление экрана не может быть private: сделай его internal"
private const val SCOPED_VIEW_TEXT =
    "Убери @ScreenScope с ScopedView: View переживёт поворот и останется со старыми данными"
private const val MISMATCH_TEXT = "OtherView не подходит к SearchViewModel"
private const val ENTRY_PLACE = "Source1.kt:12"
private const val SEARCH_STATE = "SearchViewState"
private const val OTHER_STATE = "OtherState"
private const val NO_EVENTS = "NoEvents"
private const val OTHER_EVENT = "OtherEvent"
private const val NO_ACTIONS = "NoActions"
private const val OTHER_ACTIONS = "OtherActions"
private const val SCOPED_VIEW_CODE = """
        @ScreenScope
        class ScopedView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
"""

// Базовые классы типовых экранов в своём модуле: @Inject — только у наследников.
const val BASE_CODE = """
package base

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ListState<T>(val items: List<T>) : ViewState

abstract class ListView<T> : StrataView<ListState<T>, NoEvents, NoActions>() {
    @Composable
    override fun Content(state: ListState<T>, actions: NoActions) = Unit
}

open class ListViewModel<T> : StrataViewModel<ListState<T>, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {
    override val viewState: StateFlow<ListState<T>> = MutableStateFlow(ListState(emptyList()))
    override val actions: NoActions = NoActions
}
"""

const val TYPICAL_ENTRY_CODE = """
package items

import base.ListView
import base.ListViewModel
import dagger.Component
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import javax.inject.Inject

object ItemsRoute : Route
class ItemsView @Inject constructor() : ListView<String>()
class ItemsViewModel @Inject constructor() : ListViewModel<String>()

@ScreenEntry internal val itemsEntry = screenEntry<ItemsRoute, ItemsView, ItemsViewModel>()

@Component(modules = [ItemsEntryModule::class])
interface AppComponent {
    fun screens(): Set<ScreenFactory<*>>
}
"""

fun makePrivateEntry(): String {
    return makeMistakenEntry(
        code = "@ScreenEntry private val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makePrivateError(): List<String> {
    return makeError(PRIVATE_TEXT)
}

fun makeOtherStateEntry(): String {
    return makeOtherPartEntry(
        state = OTHER_STATE,
        event = NO_EVENTS,
        actions = NO_ACTIONS,
    )
}

fun makeOtherStateError(): List<String> {
    return makeError(text = "$MISMATCH_TEXT: разные состояния — OtherState и SearchViewState")
}

fun makeOtherEventEntry(): String {
    return makeOtherPartEntry(
        state = SEARCH_STATE,
        event = OTHER_EVENT,
        actions = NO_ACTIONS,
    )
}

fun makeOtherEventError(): List<String> {
    return makeError(text = "$MISMATCH_TEXT: разные события — OtherEvent и NoEvents")
}

fun makeOtherActionsEntry(): String {
    return makeOtherPartEntry(
        state = SEARCH_STATE,
        event = NO_EVENTS,
        actions = OTHER_ACTIONS,
    )
}

fun makeOtherActionsError(): List<String> {
    return makeError(text = "$MISMATCH_TEXT: разные действия — OtherActions и NoActions")
}

fun makeOtherViewEntry(): String {
    return makeOtherPartEntry(
        state = OTHER_STATE,
        event = OTHER_EVENT,
        actions = OTHER_ACTIONS,
    )
}

fun makeOtherViewError(): List<String> {
    return makeError(
        text = "$MISMATCH_TEXT: разные состояния — OtherState и SearchViewState, " +
            "разные события — OtherEvent и NoEvents, разные действия — OtherActions и NoActions",
    )
}

// Вложенный SearchViewState: короткое имя то же, а тип другой.
fun makeSameNameEntry(): String {
    return makeOtherPartEntry(
        state = "Other.SearchViewState",
        event = NO_EVENTS,
        actions = NO_ACTIONS,
    )
}

fun makeSameNameError(): List<String> {
    return makeError(text = "$MISMATCH_TEXT: разные состояния — search.Other.SearchViewState и search.SearchViewState")
}

fun makeScopedViewEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, ScopedView, SearchViewModel>()
        $SCOPED_VIEW_CODE""",
    )
}

fun makeScopedViewError(): List<String> {
    return makeError(SCOPED_VIEW_TEXT)
}

fun makePrivateScopedEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry private val searchEntry = screenEntry<SearchRoute, ScopedView, SearchViewModel>()
        $SCOPED_VIEW_CODE""",
    )
}

fun makePrivateScopedError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: $PRIVATE_TEXT",
        "$ENTRY_PLACE: $SCOPED_VIEW_TEXT",
    )
}

fun makeAliasStateEntry(): String {
    return makeOtherPartEntry(
        state = "AliasState",
        event = NO_EVENTS,
        actions = NO_ACTIONS,
    )
}

fun makeGeneratedStateEntry(): String {
    return makeEntryCode(
        code = """@ScreenEntry internal val itemEntry = screenEntry<SearchRoute, ItemView, ItemViewModel>()

        class ItemView @Inject constructor() : StrataView<GeneratedState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: GeneratedState, actions: NoActions) = Unit
        }

        class ItemViewModel @Inject constructor() :
            StrataViewModel<GeneratedState, NoEvents, NoActions, SearchRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<GeneratedState> = MutableStateFlow(GeneratedState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

private fun makeError(text: String): List<String> {
    return listOf(COMPILATION_ERROR, "$ENTRY_PLACE: $text")
}

private fun makeOtherPartEntry(
    state: String,
    event: String,
    actions: String,
): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, OtherView, SearchViewModel>()

        class OtherState : ViewState
        interface OtherEvent : ViewNews
        interface OtherActions : ViewActions
        object Other { class SearchViewState : ViewState }
        typealias AliasState = SearchViewState

        class OtherView @Inject constructor() : StrataView<$state, $event, $actions>() {
            @Composable
            override fun Content(state: $state, actions: $actions) = Unit
        }
        """,
    )
}

private fun makeMistakenEntry(code: String): String {
    return makeEntryCode(code = "$code\n$VIEW_MODEL_CODE")
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeEntryCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
    """
}
