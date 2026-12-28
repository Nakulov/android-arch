package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.strata.dagger.ksp.COMPILED
import io.github.nakulov.strata.dagger.ksp.CONTAINER_CODE
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val BASE_CLASS = "Если это базовый класс, убери @Inject"
private const val VIEW_MODEL_ADVICE = "никто не использует: добавь @ScreenEntry или @ActivityEntry. $BASE_CLASS"
private const val SCREEN_ADVICE = "никто не использует: добавь @ScreenEntry. $BASE_CLASS"
private const val SCREEN_PARTS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val SCREEN_BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val VIEW_MODEL_BODY = """{
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }"""

const val ITEM_VIEW_MODEL = "class ItemViewModel @Inject constructor() : BaseViewModel()"
const val JAKARTA_VIEW_MODEL = "class ItemViewModel @jakarta.inject.Inject constructor() : BaseViewModel()"
const val MANUAL_VIEW_MODEL = "class ItemViewModel : BaseViewModel()"
const val GENERATED_BASE_VIEW_MODEL =
    "class ItemViewModel @Inject constructor() : GeneratedViewModel() $VIEW_MODEL_BODY"
const val ABSTRACT_SCREEN = """
        @ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        abstract class SearchScreen($SCREEN_PARTS) : $SCREEN_BASE
        $VIEW_MODEL_CODE"""
const val CONTAINER = """
        $CONTAINER_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE"""

fun makeUndeclaredLibrary(): String {
    return makeModuleCode(
        code = """
        class SearchScreen @Inject constructor($SCREEN_PARTS) : $SCREEN_BASE
        $VIEW_MODEL_CODE
        $ITEM_VIEW_MODEL""",
    )
}

fun makeApp(code: String = ""): String {
    return makeModuleCode(
        code = """@StrataApp @Component(modules = [StrataAppModule::class]) interface AppComponent {
            fun stackFactory(): StackFactory<MainStack>
        }
        $code""",
    )
}

fun makeDeclaringApp(): String {
    return makeApp(
        code = """
        object ItemRoute : Route
        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, ItemViewModel>()""",
    )
}

// Исходников модуля у приложения нет: предупреждения — на его компоненте.
fun makeUnusedLibraryWarnings(): List<String> {
    return listOf(
        COMPILED,
        "Source0.kt:18: ItemViewModel $VIEW_MODEL_ADVICE",
        "Source0.kt:18: SearchScreen $SCREEN_ADVICE",
    )
}

fun makeItemWarning(): List<String> {
    return listOf(COMPILED, "Source1.kt:18: ItemViewModel $VIEW_MODEL_ADVICE")
}

fun makeContainerWarning(): List<String> {
    return listOf(COMPILED, "Source1.kt:18: HomeScreen $SCREEN_ADVICE")
}

private fun makeModuleCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.ContainerScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code

        abstract class BaseViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) $VIEW_MODEL_BODY
    """
}
