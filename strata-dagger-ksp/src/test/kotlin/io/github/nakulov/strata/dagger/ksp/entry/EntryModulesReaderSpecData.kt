package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val TITLE_ENTRY = "TitleEntryModule::class"
private const val TITLE_MODULE = """
        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(): String = "title"
        }
"""

// String без модуля Dagger создать не может: экран собирается, только если модуль подключён.
private const val TITLE_VIEW = """
        class TitleView @Inject constructor(
            title: String,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
"""

fun makeTwoModulesEntry(): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [TitleModule::class, CountModule::class])
        internal val titleEntry = createScreenEntry<SearchRoute, TitleView, CountViewModel>()

        @Module
        internal object CountModule {
            @Provides
            fun provideCount(): Int = 1
        }

        class CountRouter @Inject constructor(
            count: Int,
            logger: StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        class CountViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, CountRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        $TITLE_MODULE
        $TITLE_VIEW""",
    )
}

fun makeCustomScreenModulesEntry(): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [TitleModule::class])
        internal val titleEntry = createCustomScreenEntry<SearchRoute, TitleScreen>()

        class TitleScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            title: String,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
        $TITLE_MODULE
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasModuleEntry(): String {
    return makeTitleCode(
        module = "AliasModule",
        code = """
        internal typealias AliasModule = TitleModule
        $TITLE_MODULE""",
    )
}

fun makeGeneratedModuleEntry(): String {
    return makeTitleCode(module = "GeneratedModule", code = "")
}

fun makeForeignModuleEntry(): String {
    return makeModulesCode(
        modules = "SearchEntryModule::class, TitleEntryModule::class",
        code = """
        object TitleRoute : Route

        @ScreenEntry(modules = [TitleModule::class])
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry
        internal val titleEntry = createScreenEntry<TitleRoute, TitleView, SearchViewModel>()
        $TITLE_MODULE
        $TITLE_VIEW
        $VIEW_MODEL_CODE""",
    )
}

fun makeForeignModuleError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:20: [Dagger/MissingBinding] java.lang.String cannot be provided without an @Inject constructor " +
            "or an @Provides-annotated method.",
    )
}

// Без компонента приложения: иначе добавилась бы ошибка Dagger о ненайденном модуле экрана.
fun makeMissingModuleEntry(): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*

        @ScreenEntry(modules = [MissingModule::class])
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        $VIEW_MODEL_CODE"""
}

fun makeMissingModuleError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:5:33 Unresolved reference 'MissingModule'.")
}

private fun makeTitleCode(module: String, code: String): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [$module::class])
        internal val titleEntry = createScreenEntry<SearchRoute, TitleView, SearchViewModel>()
        $code
        $TITLE_VIEW
        $VIEW_MODEL_CODE""",
    )
}

private fun makeModulesCode(modules: String, code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.ScreenFactory
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        @Component(modules = [$modules])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code
    """
}
