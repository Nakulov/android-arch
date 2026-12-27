package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeScreenCode.
private const val ENTRY_PLACE = "Source1.kt:13"
private const val NO_INJECT_ERROR = "$ENTRY_PLACE: Добавь @Inject конструктору SearchScreen: экран создаёт Dagger"
private const val SCOPED_SCREEN_ERROR =
    "$ENTRY_PLACE: Убери @ScreenScope с SearchScreen: экран переживёт поворот вместе со старой View"
private const val STACK_SCOPE_REASON = "один объект достался бы всем экранам стека"
private const val ENTRY =
    "@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()"
private const val PARTS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"

fun makeManualScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class SearchScreen($PARTS) : $BASE""",
    )
}

fun makeManualScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, NO_INJECT_ERROR)
}

fun makeScopedScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        @ScreenScope class SearchScreen @Inject constructor($PARTS) : $BASE""",
    )
}

fun makeScopedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, SCOPED_SCREEN_ERROR)
}

fun makeScopedViewScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class SearchScreen @Inject constructor(
            parts: ScreenParts<ScopedView, SearchViewModel, SearchRouter>,
        ) : $BASE

        @ScreenScope
        class ScopedView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }""",
    )
}

fun makeScopedViewScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с ScopedView: View переживёт поворот и останется со старыми данными",
    )
}

fun makeStackScopedScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        @StackScope class SearchScreen @Inject constructor($PARTS) : $BASE""",
    )
}

fun makeStackScopedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @StackScope с SearchScreen: $STACK_SCOPE_REASON",
    )
}

fun makeStackScopedPartsScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class SearchScreen @Inject constructor(
            parts: ScreenParts<ScopedView, ScopedViewModel, ScopedRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, ScopedRouter, ScopedViewModel>(
            ScopedViewModel::class,
            parts,
        )

        @StackScope
        class ScopedView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }

        @StackScope
        class ScopedRouter @Inject constructor(
            logger: io.github.nakulov.strata.screen.log.StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }""",
        viewModelCode = """
        @StackScope
        class ScopedViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, ScopedRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }""",
    )
}

fun makeStackScopedPartsScreenErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @StackScope с ScopedView: $STACK_SCOPE_REASON",
        "$ENTRY_PLACE: Убери @StackScope с ScopedViewModel: $STACK_SCOPE_REASON",
        "$ENTRY_PLACE: Убери @StackScope с ScopedRouter: $STACK_SCOPE_REASON",
    )
}

fun makeMistakenScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry private val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        @ScreenScope class SearchScreen($PARTS) : $BASE""",
    )
}

fun makeMistakenScreenErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Объявление экрана не может быть private: сделай его internal",
        NO_INJECT_ERROR,
        SCOPED_SCREEN_ERROR,
    )
}

fun makeNoPartsScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class PartsHolder($PARTS) { val value = parts }
        class SearchScreen @Inject constructor(holder: PartsHolder) :
            InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
                SearchViewModel::class,
                holder.value,
            )
        @dagger.Component(modules = [SearchEntryModule::class])
        interface AppComponent {
            fun screens(): Set<io.github.nakulov.strata.navigation.screen.ScreenFactory<*>>
        }""",
    )
}

fun makeNoPartsScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:21: [Dagger/MissingBinding] search.PartsHolder cannot be provided without an @Inject constructor " +
            "or an @Provides-annotated method.",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeScreenCode(code: String, viewModelCode: String = VIEW_MODEL_CODE): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*
        $code
        $viewModelCode
    """
}
