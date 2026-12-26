package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val SEARCH_MODULE = "SearchEntryModule::class"
private const val ITEM_MODULE = "ItemEntryModule::class"
private const val SEARCH_ENTRY =
    "@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()"
private const val SEARCH_SCREEN_CODE = """
        class Analytics @Inject constructor()

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            analytics: Analytics,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
"""

// Первая строка кода случая в makeContainerCode.
private const val CONTAINER_PLACE = "Source1.kt:18"
private const val CONTAINER_ROUTE_CODE = "class HomeRoute : Route"
private const val CONTAINER_ENTRY =
    "@ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()"
private const val CONTAINER_PARTS = "parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>"
private const val CONTAINER_BASE =
    "InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(" +
        "SearchViewModel::class, parts)"
private const val CONTAINER_CODE = "class HomeScreen @Inject constructor($CONTAINER_PARTS) : $CONTAINER_BASE"
private const val CONTAINER_APP_CODE = """
        @Component(modules = [HomeEntryModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
"""

const val CUSTOM_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
import io.github.nakulov.strata.dagger.screen.RouterFactory
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.OptIn

@Module(includes = [SearchEntryBindings::class])
public object SearchEntryModule

@Module(subcomponents = [SearchEntryComponent::class])
internal object SearchEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: SearchEntryComponent.Factory): ScreenFactory<*> = screen<SearchRoute>(searchEntry.presentation, searchEntry.transitions) { route ->
    rememberInjectedScreen(
      key = "search.searchEntry",
      componentSupplier = { components.create() },
      screenFunction = { component -> component.screen() },
    ).Content()
  }
}

@Subcomponent(modules = [SearchEntryRouterBindings::class])
@ScreenScope
internal interface SearchEntryComponent {
  public fun screen(): SearchScreen

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): SearchEntryComponent
  }
}

@Subcomponent
internal interface SearchEntryRouterComponent {
  public fun router(): SearchRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance navigator: Navigator, @BindsInstance logger: StrataScreenLogger): SearchEntryRouterComponent
  }
}

@Module(subcomponents = [SearchEntryRouterComponent::class])
internal object SearchEntryRouterBindings {
  @Provides
  public fun provideRouters(components: SearchEntryRouterComponent.Factory): RouterFactory<SearchRouter> = RouterFactory { navigator, logger -> components.create(navigator, logger).router() }
}
"""

fun makeCustomScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """$SEARCH_ENTRY
        $SEARCH_SCREEN_CODE
        $VIEW_MODEL_CODE""",
    )
}

// Данные получает сам класс экрана.
fun makeParamsScreen(): String {
    return makeScreenCode(
        module = ITEM_MODULE,
        code = """
        class ItemRoute(val id: Long) : Route
        class ItemParams(val id: Long)

        class ItemScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            params: ItemParams,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val itemEntry = createCustomScreenEntry<ItemRoute, ItemParams, ItemScreen>(
            paramsFunction = { route -> ItemParams(route.id) },
        )
        $VIEW_MODEL_CODE""",
    )
}

fun makeResultScreen(): String {
    return makeScreenCode(
        module = "PickerEntryModule::class",
        code = """
        class PickedItem : NavigationResult
        class PickerRoute : ResultRoute<PickedItem>

        @ScreenEntry internal val pickerEntry = createCustomScreenEntry<PickerRoute, SearchScreen>()
        $SEARCH_SCREEN_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeNoNavigationScreen(): String {
    return makeItemScreen(router = "NoNavigationRouter")
}

fun makeGeneratedRouterScreen(): String {
    return makeItemScreen(router = "GeneratedRouter")
}

// Базовые классы свои, @Inject — только у последнего. Типы ViewModel и Router видны через параметры баз.
fun makeTwoBasesScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        abstract class AppScreen<S : ViewState, R : Router<*, NoActions>, VM : StrataViewModel<S, NoEvents, NoActions, R>>(
            viewModelClass: KClass<VM>,
            parts: ScreenParts<out StrataView<S, NoEvents, NoActions>, VM, R>,
        ) : InjectedScreen<S, NoEvents, NoActions, R, VM>(viewModelClass, parts)

        abstract class ListScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>>(
            viewModelClass: KClass<VM>,
            parts: ScreenParts<SearchView, VM, SearchRouter>,
        ) : AppScreen<SearchViewState, SearchRouter, VM>(viewModelClass, parts)

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : ListScreen<SearchViewModel>(SearchViewModel::class, parts)

        $SEARCH_ENTRY
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        typealias AliasScreen = SearchScreen
        typealias AliasViewModel = SearchViewModel

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, AliasViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, AliasScreen>()
        $VIEW_MODEL_CODE""",
    )
}

fun makeGenericScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        class Analytics @Inject constructor()

        class SearchScreen<T : Any> @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            tracker: T,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen<Analytics>>()
        $VIEW_MODEL_CODE""",
    )
}

fun makeCustomContainer(): String {
    return makeContainerCode(
        code = """$CONTAINER_ENTRY
        $CONTAINER_ROUTE_CODE
        $CONTAINER_CODE
        $CONTAINER_APP_CODE""",
    )
}

// Данные получает сам класс контейнера.
fun makeParamsCustomContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute(val title: String) : Route
        class HomeParams(val title: String)
        class HomeScreen @Inject constructor($CONTAINER_PARTS, params: HomeParams) : $CONTAINER_BASE

        @ScreenEntry
        internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeParams, HomeScreen>(
            stackBack = StackBack.Close,
            paramsFunction = { route -> HomeParams(route.title) },
        )
        $CONTAINER_APP_CODE""",
    )
}

fun makeResultCustomContainer(): String {
    return makeContainerCode(
        code = """$CONTAINER_ENTRY
        class PickedItem : NavigationResult
        class HomeRoute : ResultRoute<PickedItem>
        $CONTAINER_CODE
        $CONTAINER_APP_CODE""",
    )
}

// Базовый класс свой, @Inject — только у последнего. Типы ViewModel и Router видны через параметры базы.
fun makeBaseCustomContainer(): String {
    return makeContainerCode(
        code = """$CONTAINER_ENTRY
        $CONTAINER_ROUTE_CODE

        abstract class AppContainerScreen<
            R : Router<*, NoActions>,
            VM : StrataViewModel<SearchViewState, NoEvents, NoActions, R>,
        >(
            viewModelClass: KClass<VM>,
            parts: ScreenParts<out StrataContainerView<SearchViewState, NoEvents, NoActions>, VM, R>,
        ) : InjectedContainerScreen<SearchViewState, NoEvents, NoActions, R, VM>(viewModelClass, parts)

        class HomeScreen @Inject constructor($CONTAINER_PARTS) :
            AppContainerScreen<SearchRouter, SearchViewModel>(SearchViewModel::class, parts)
        $CONTAINER_APP_CODE""",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
fun makeManualContainer(): String {
    return makeContainerCode(
        code = """$CONTAINER_ENTRY
        $CONTAINER_ROUTE_CODE
        class HomeScreen($CONTAINER_PARTS) : $CONTAINER_BASE""",
    )
}

fun makeManualContainerError(): List<String> {
    return listOf(COMPILATION_ERROR, "$CONTAINER_PLACE: Добавь @Inject конструктору HomeScreen: экран создаёт Dagger")
}

fun makeScopedContainer(): String {
    return makeContainerCode(
        code = """$CONTAINER_ENTRY
        $CONTAINER_ROUTE_CODE
        @ScreenScope $CONTAINER_CODE""",
    )
}

fun makeScopedContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$CONTAINER_PLACE: Убери @ScreenScope с HomeScreen: экран переживёт поворот вместе со старой View",
    )
}

private fun makeContainerCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlin.reflect.KClass
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        $code
        $VIEW_MODEL_CODE

        class HomeStacks @Inject constructor() : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
        }

        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
    """
}

private fun makeItemScreen(router: String): String {
    return makeScreenCode(
        module = ITEM_MODULE,
        code = """
        class ItemViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, $router>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        class ItemScreen @Inject constructor(
            parts: ScreenParts<SearchView, ItemViewModel, $router>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, $router, ItemViewModel>(
            ItemViewModel::class,
            parts,
        )

        @ScreenEntry internal val itemEntry = createCustomScreenEntry<SearchRoute, ItemScreen>()
        """,
    )
}

private fun makeScreenCode(module: String, code: String): String {
    return """
        package search

        import dagger.Component
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.screen.ScreenFactory
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlin.reflect.KClass
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        @Component(modules = [$module])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }

        $code
    """
}
