package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val PRIVATE_TEXT = "Объявление экрана не может быть private: сделай его internal"
private const val SCOPED_VIEW_TEXT =
    "Убери @ScreenScope с ScopedView: View переживёт поворот и останется со старыми данными"
private const val MISMATCH_TEXT = "OtherView не подходит к SearchViewModel"
private const val STATES_MISMATCH_TEXT = "ItemView не подходит к ItemViewModel: разные состояния"
private const val STACK_SCOPE_REASON = "один объект достался бы всем экранам стека"
private const val ENTRY_PLACE = "Source1.kt:14"
private const val GENERATED_STATE = "GeneratedState"
private const val BASE_STATE = "BaseState"
private const val CHILD_STATE = "ChildState"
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

@ScreenEntry internal val itemsEntry = createScreenEntry<ItemsRoute, ItemsView, ItemsViewModel>()

@Component(modules = [ItemsEntryModule::class])
interface AppComponent {
    fun screens(): Set<ScreenFactory<*>>
}
"""

fun makePrivateEntry(): String {
    return makeMistakenEntry(
        code = "@ScreenEntry private val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makePrivateError(): List<String> {
    return makeError(PRIVATE_TEXT)
}

fun makePrivateStackEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry(stack = FilterStack::class) internal val searchEntry =
            createScreenEntry<SearchRoute, SearchView, SearchViewModel>()

        private interface FilterStack : Stack
        """,
    )
}

fun makePrivateStackError(): List<String> {
    return makeError(text = "Стек FilterStack не может быть private: приложение его не увидит, убери private")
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

fun makeOtherArgumentEntry(): String {
    return makeStatesEntry(viewState = "ListState<String>", viewModelState = "ListState<Int>")
}

fun makeOtherArgumentError(): List<String> {
    return makeError(
        text = "$STATES_MISMATCH_TEXT — search.ListState<kotlin.String> и search.ListState<kotlin.Int>",
    )
}

fun makeBaseViewStateEntry(): String {
    return makeStatesEntry(BASE_STATE, CHILD_STATE)
}

fun makeBaseViewStateError(): List<String> {
    return makeError(text = "$STATES_MISMATCH_TEXT — $BASE_STATE и $CHILD_STATE")
}

fun makeChildViewStateEntry(): String {
    return makeStatesEntry(CHILD_STATE, BASE_STATE)
}

fun makeChildViewStateError(): List<String> {
    return makeError(text = "$STATES_MISMATCH_TEXT — $CHILD_STATE и $BASE_STATE")
}

fun makeScopedViewEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, ScopedView, SearchViewModel>()
        $SCOPED_VIEW_CODE""",
    )
}

fun makeScopedViewError(): List<String> {
    return makeError(SCOPED_VIEW_TEXT)
}

fun makePrivateScopedEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry private val searchEntry = createScreenEntry<SearchRoute, ScopedView, SearchViewModel>()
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

fun makeStackScopedEntry(): String {
    return makeEntryCode(
        code = """@ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, ItemView, ItemViewModel>()

        @StackScope
        class ItemView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }

        @StackScope
        class ItemRouter @Inject constructor(logger: StrataScreenLogger) :
            Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        @StackScope
        class ItemViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, ItemRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

fun makeStackScopedError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @StackScope с ItemView: $STACK_SCOPE_REASON",
        "$ENTRY_PLACE: Убери @StackScope с ItemViewModel: $STACK_SCOPE_REASON",
        "$ENTRY_PLACE: Убери @StackScope с ItemRouter: $STACK_SCOPE_REASON",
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
    return makeStatesEntry(GENERATED_STATE, GENERATED_STATE)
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
        code = """@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, OtherView, SearchViewModel>()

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

// Экран со своей ViewModel: состояние задаётся и у View, и у ViewModel.
private fun makeStatesEntry(viewState: String, viewModelState: String): String {
    return makeEntryCode(
        code = """@ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, ItemView, ItemViewModel>()

        class ListState<T> : ViewState
        open class BaseState : ViewState
        class ChildState : BaseState()

        class ItemView @Inject constructor() : StrataView<$viewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: $viewState, actions: NoActions) = Unit
        }

        class ItemViewModel @Inject constructor() :
            StrataViewModel<$viewModelState, NoEvents, NoActions, SearchRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<$viewModelState> = MutableStateFlow($viewModelState())
            override val actions: NoActions = NoActions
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
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
    """
}
