package io.github.nakulov.strata.dagger.ksp

const val COMPILED = "OK"
const val COMPILATION_ERROR = "COMPILATION_ERROR"

// Экран поиска, общий для всех случаев: каждый случай добавляет своё объявление.
const val SCREEN_CODE = """
package search

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import javax.inject.Inject

object SearchRoute : Route

class SearchViewState : ViewState

class SearchView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: NoActions) = Unit
}

class SearchRouter @Inject constructor(
    navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {

    override fun onNavigation(news: NoNavigation) = Unit
}
"""

// ViewModel экрана поиска — отдельно: процессор требует объявить её в том же модуле, поэтому её добавляет только код,
// который её объявляет. Полные имена вместо импортов: она дописывается в конец чужого файла.
const val VIEW_MODEL_CODE = """
class SearchViewModel @javax.inject.Inject constructor() : io.github.nakulov.strata.screen.viewmodel.StrataViewModel<
    SearchViewState,
    io.github.nakulov.strata.screen.news.NoEvents,
    io.github.nakulov.strata.screen.view.NoActions,
    SearchRouter,
>(
    features = emptyList(),
    eventClass = io.github.nakulov.strata.screen.news.NoEvents::class,
) {

    override val viewState = kotlinx.coroutines.flow.MutableStateFlow(SearchViewState())
    override val actions = io.github.nakulov.strata.screen.view.NoActions
}
"""

// Контейнер, общий для спек: маршрут HomeRoute и импорты добавляет код случая.
const val CONTAINER_PARTS = "parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>"
const val CONTAINER_BASE =
    "InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(" +
        "SearchViewModel::class, parts)"
const val CONTAINER_CODE = "class HomeScreen @Inject constructor($CONTAINER_PARTS) : $CONTAINER_BASE"
const val SEARCH_STACKS_CODE = """
        class HomeStacks @Inject constructor() : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
        }
"""
const val HOME_VIEW_CODE = """
        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
"""

// Activity, общая для спек. ACTIVITY_PLACE — строка кода случая в makeActivityPartsCode.
const val ACTIVITY_PLACE = "Source1.kt:18"
const val ACTIVITY_BASE =
    "InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, MainView, MainViewModel>(MainViewModel::class)"
const val START_ROUTE = "override val startRoute: Route = SearchRoute"
private const val ACTIVITY_IMPORTS = """
        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow"""

const val PLAIN_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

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
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.dagger.screen.plainScreen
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
      screenFunction = { component -> plainScreen(SearchViewModel::class, component.parts()) },
    ).Content()
  }
}

@Subcomponent(modules = [SearchEntryRouterBindings::class])
@ScreenScope
internal interface SearchEntryComponent {
  public fun parts(): ScreenParts<SearchView, SearchViewModel, SearchRouter>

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

const val PARAMS_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
import io.github.nakulov.strata.dagger.screen.NoNavigationModule
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.dagger.screen.plainScreen
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import kotlin.OptIn

@Module(includes = [FoundItemEntryBindings::class])
public object FoundItemEntryModule

@Module(subcomponents = [FoundItemEntryComponent::class])
internal object FoundItemEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: FoundItemEntryComponent.Factory): ScreenFactory<*> = screen<FoundItemRoute>(foundItemEntry.presentation, foundItemEntry.transitions) { route ->
    rememberInjectedScreen(
      key = "search.foundItemEntry",
      componentSupplier = { components.create(foundItemEntry.paramsFunction(route)) },
      screenFunction = { component -> plainScreen(FoundItemViewModel::class, component.parts()) },
    ).Content()
  }
}

@Subcomponent(modules = [NoNavigationModule::class])
@ScreenScope
internal interface FoundItemEntryComponent {
  public fun parts(): ScreenParts<SearchView, FoundItemViewModel, NoNavigationRouter>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance params: FoundItemParams): FoundItemEntryComponent
  }
}
"""

const val RESULT_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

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
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.dagger.screen.plainScreen
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.OptIn

@Module(includes = [PickerEntryBindings::class])
public object PickerEntryModule

@Module(subcomponents = [PickerEntryComponent::class])
internal object PickerEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: PickerEntryComponent.Factory): ScreenFactory<*> = screen<PickerRoute, _>(pickerEntry.presentation, pickerEntry.transitions) { route ->
    rememberInjectedScreen(
      key = "search.pickerEntry",
      componentSupplier = { components.create() },
      screenFunction = { component -> plainScreen(SearchViewModel::class, component.parts()) },
    ).Content()
  }
}

@Subcomponent(modules = [PickerEntryRouterBindings::class])
@ScreenScope
internal interface PickerEntryComponent {
  public fun parts(): ScreenParts<SearchView, SearchViewModel, SearchRouter>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): PickerEntryComponent
  }
}

@Subcomponent
internal interface PickerEntryRouterComponent {
  public fun router(): SearchRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance navigator: Navigator, @BindsInstance logger: StrataScreenLogger): PickerEntryRouterComponent
  }
}

@Module(subcomponents = [PickerEntryRouterComponent::class])
internal object PickerEntryRouterBindings {
  @Provides
  public fun provideRouters(components: PickerEntryRouterComponent.Factory): RouterFactory<SearchRouter> = RouterFactory { navigator, logger -> components.create(navigator, logger).router() }
}
"""

const val INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import kotlin.OptIn
import search.SearchEntryModule
import search.SearchRoute

@ModuleIndex(
  module = SearchEntryModule::class,
  route = SearchRoute::class,
  entry = "search.searchEntry",
  stack = MainStack::class,
  ownContainer = "",
  parentContainer = "",
  uses = ["search.SearchViewModel"],
)
public object search_SearchEntryModule
"""

fun makeCompiled(): List<String> {
    return listOf(COMPILED)
}

fun makeMissingRoute(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:19: [Dagger/MissingBinding] search.ItemRoute cannot be provided without an @Inject constructor " +
            "or an @Provides-annotated method.",
    )
}

// Объект @ScreenScope создаёт компонент экрана, а навигация и лог есть только в компоненте Router.
fun makeMissingRouterParts(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:19: [Dagger/MissingBinding] io.github.nakulov.strata.navigation.holder.Navigator cannot be " +
            "provided without an @Provides-annotated method.",
        "Source1.kt:19: [Dagger/MissingBinding] io.github.nakulov.strata.screen.log.StrataScreenLogger cannot be " +
            "provided without an @Provides-annotated method.",
    )
}

fun makePlainEntry(): String {
    return makeSearchEntryCode(
        modules = "SearchEntryModule::class",
        code = "@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

// Экран без навигации с данными: у созданного кода нет компонента Router.
fun makeParamsEntry(): String {
    return makeEntryCode(
        modules = "FoundItemEntryModule::class",
        code = """
            class FoundItemRoute(val id: Long) : Route
            class FoundItemParams(val id: Long)

            class FoundItemViewModel @Inject constructor(
                params: FoundItemParams,
            ) : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry
            internal val foundItemEntry = createScreenEntry<FoundItemRoute, FoundItemParams, SearchView, FoundItemViewModel>(
                paramsFunction = { route -> FoundItemParams(route.id) },
            )
        """,
    )
}

fun makeComplexParamsEntry(): String {
    return makeSearchEntryCode(
        modules = "FilterEntryModule::class",
        code = """
            class FilterRoute : Route
            open class Filter

            class FilterView @Inject constructor(
                filters: Map<String, List<Filter>?>,
            ) : StrataView<SearchViewState, NoEvents, NoActions>() {
                @Composable
                override fun Content(state: SearchViewState, actions: NoActions) = Unit
            }

            @ScreenEntry
            internal val filterEntry =
                createScreenEntry<FilterRoute, Map<String, List<Filter>?>, FilterView, SearchViewModel>(
                    paramsFunction = { emptyMap() },
                )
        """,
    )
}

fun makeResultEntry(): String {
    return makeSearchEntryCode(
        modules = "PickerEntryModule::class",
        code = """
            class PickedItem : NavigationResult
            interface PickRoute : ResultRoute<PickedItem>
            class PickerRoute : PickRoute

            @ScreenEntry internal val pickerEntry = createScreenEntry<PickerRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeTwoRoutesEntry(): String {
    return makeSearchEntryCode(
        modules = "SearchEntryModule::class, HistoryEntryModule::class",
        code = """
            object HistoryRoute : Route

            @ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
            @ScreenEntry internal val historyEntry = createScreenEntry<HistoryRoute, SearchView, SearchViewModel>()
        """,
    )
}

// Router виден только через параметр промежуточного класса.
fun makeBaseViewModelEntry(): String {
    return makeEntryCode(
        modules = "BaseEntryModule::class",
        code = """
            class BaseRouter<A : ViewActions> @Inject constructor(
                logger: StrataScreenLogger,
            ) : Router<NoNavigation, A>(NoNavigation::class, logger) {
                override fun onNavigation(news: NoNavigation) = Unit
            }

            abstract class BaseViewModel<S : ViewState, A : ViewActions> : StrataViewModel<S, NoEvents, A, BaseRouter<A>>(
                features = emptyList(),
                eventClass = NoEvents::class,
            )

            class ItemViewModel @Inject constructor() : BaseViewModel<SearchViewState, NoActions>() {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val baseEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeRouteInjectedEntry(): String {
    return makeSearchEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            class ItemRoute(val id: Long) : Route

            class ItemView @Inject constructor(
                route: ItemRoute,
            ) : StrataView<SearchViewState, NoEvents, NoActions>() {
                @Composable
                override fun Content(state: SearchViewState, actions: NoActions) = Unit
            }

            @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, ItemView, SearchViewModel>()
        """,
    )
}

fun makeScopedRouterEntry(): String {
    return makeEntryCode(
        modules = "ScopedEntryModule::class",
        code = """
            @ScreenScope
            class ScopedRouter @Inject constructor(
                navigator: Navigator,
                logger: StrataScreenLogger,
            ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
                override fun onNavigation(news: NoNavigation) = Unit
            }

            class ScopedViewModel @Inject constructor() :
                StrataViewModel<SearchViewState, NoEvents, NoActions, ScopedRouter>(
                    features = emptyList(),
                    eventClass = NoEvents::class,
                ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val scopedEntry = createScreenEntry<SearchRoute, SearchView, ScopedViewModel>()
        """,
    )
}

fun makeGeneratedRouterEntry(): String {
    return makeEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            class ItemViewModel @Inject constructor() :
                StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                    features = emptyList(),
                    eventClass = NoEvents::class,
                ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeGeneratedViewModelEntry(): String {
    return makeEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            class ItemViewModel @Inject constructor() : GeneratedViewModel() {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeConnectActionEntry(): String {
    return makeOwnConnectEntry(connect = "fun connect(device: Device) = Unit")
}

fun makeConnectFunctionEntry(): String {
    return makeOwnConnectEntry(connect = "fun connect() = Unit")
}

private fun makeOwnConnectEntry(connect: String): String {
    return makeEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            class Device

            class ItemViewModel @Inject constructor() :
                StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
                    features = emptyList(),
                    eventClass = NoEvents::class,
                ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions

                $connect
            }

            @ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeAliasEntry(): String {
    return makeSearchEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            typealias ItemRoute = SearchRoute
            typealias ItemViewModel = SearchViewModel

            @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeMissingViewModelEntry(): String {
    return makeWrongEntry(
        code = "@ScreenEntry val itemEntry = createScreenEntry<SearchRoute, SearchView, MissingViewModel>()",
    )
}

fun makeMissingViewModel(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:5:73 Unresolved reference 'MissingViewModel'.",
    )
}

fun makeTextEntry(): String {
    return makeWrongEntry(code = "@ScreenEntry val itemEntry = SearchRoute.toString()")
}

fun makeNestedEntry(): String {
    return makeWrongEntry(
        code = """object Entries { @ScreenEntry val item = createScreenEntry<SearchRoute, SearchView, SearchViewModel>() }
        $VIEW_MODEL_CODE""",
    )
}

fun makeNotScreenEntry(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт функция " +
            "объявления экрана, например createScreenEntry<…>(…)",
    )
}

fun makeMissingStackActivity(): String {
    return makeActivityPartsCode(
        code = """@ActivityEntry(stack = MissingStack::class) class MainActivity : $ACTIVITY_BASE { $START_ROUTE }

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent""",
    )
}

fun makeMissingStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Тип в объявлении Activity не найден, поэтому StrataAppModule не создан",
        "e: [ksp] ComponentProcessingStep was unable to process 'search.AppComponent' because 'StrataAppModule' " +
            "could not be resolved.",
    )
}

// Части Activity, общие для спек. Проверяемый код — первым после импортов: место ошибки у всех случаев одно.
fun makeActivityPartsCode(
    code: String,
    viewScope: String = "",
    partScope: String = "",
): String {
    return """
        package search

        $ACTIVITY_IMPORTS

        $code

        $viewScope
        class MainView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }

        $partScope
        class MainRouter @Inject constructor(
            logger: StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        $partScope
        class MainViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, MainRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
    """
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о пустом наборе экранов.
private fun makeWrongEntry(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*

        $code
    """
}

// Объявление с SearchViewModel.
private fun makeSearchEntryCode(modules: String, code: String): String {
    return makeEntryCode(modules, code = "$code\n$VIEW_MODEL_CODE")
}

private fun makeEntryCode(modules: String, code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.holder.Navigator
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
