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
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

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

class SearchViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
    override val actions: NoActions = NoActions
}
"""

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
      componentSupplier = { components.create(foundItemEntry.params(route)) },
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
import kotlin.OptIn
import search.SearchEntryModule

@ModuleIndex(module = SearchEntryModule::class)
public object search_SearchEntryModule
"""

const val UNDERSCORE_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn
import search.Found_itemModule

@ModuleIndex(module = Found_itemModule::class)
public object search_Found__itemModule
"""

const val UNDERSCORE_PACKAGE_ENTRY_CODE = """
package search_Found

import io.github.nakulov.strata.dagger.entry.*
import search.*

@ScreenEntry internal val item = screenEntry<SearchRoute, SearchView, SearchViewModel>()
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
    return makeEntryCode(
        modules = "SearchEntryModule::class",
        code = "@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makeUnderscoreEntry(): String {
    return makeEntryCode(
        modules = "Found_itemModule::class",
        code = "@ScreenEntry internal val found_item = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makeUnderscoreModuleEntry(): String {
    return makeEntryCode(
        modules = "Found_ItemModule::class",
        code = "@ScreenEntry internal val found_Item = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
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
            internal val foundItemEntry = screenEntry<FoundItemRoute, FoundItemParams, SearchView, FoundItemViewModel>(
                params = { route -> FoundItemParams(route.id) },
            )
        """,
    )
}

fun makeComplexParamsEntry(): String {
    return makeEntryCode(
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
                screenEntry<FilterRoute, Map<String, List<Filter>?>, FilterView, SearchViewModel>(
                    params = { emptyMap() },
                )
        """,
    )
}

fun makeResultEntry(): String {
    return makeEntryCode(
        modules = "PickerEntryModule::class",
        code = """
            class PickedItem : NavigationResult
            interface PickRoute : ResultRoute<PickedItem>
            class PickerRoute : PickRoute

            @ScreenEntry internal val pickerEntry = screenEntry<PickerRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeTwoRoutesEntry(): String {
    return makeEntryCode(
        modules = "SearchEntryModule::class, HistoryEntryModule::class",
        code = """
            object HistoryRoute : Route

            @ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
            @ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()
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

            @ScreenEntry internal val baseEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeRouteInjectedEntry(): String {
    return makeEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            class ItemRoute(val id: Long) : Route

            class ItemView @Inject constructor(
                route: ItemRoute,
            ) : StrataView<SearchViewState, NoEvents, NoActions>() {
                @Composable
                override fun Content(state: SearchViewState, actions: NoActions) = Unit
            }

            @ScreenEntry internal val itemEntry = screenEntry<ItemRoute, ItemView, SearchViewModel>()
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

            @ScreenEntry internal val scopedEntry = screenEntry<SearchRoute, SearchView, ScopedViewModel>()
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

            @ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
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

            @ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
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

            @ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeAliasEntry(): String {
    return makeEntryCode(
        modules = "ItemEntryModule::class",
        code = """
            typealias ItemRoute = SearchRoute
            typealias ItemViewModel = SearchViewModel

            @ScreenEntry internal val itemEntry = screenEntry<ItemRoute, SearchView, ItemViewModel>()
        """,
    )
}

fun makeMissingViewModelEntry(): String {
    return makeWrongEntry(
        code = "@ScreenEntry val itemEntry = screenEntry<SearchRoute, SearchView, MissingViewModel>()",
    )
}

fun makeMissingViewModel(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:5:67 Unresolved reference 'MissingViewModel'.",
    )
}

fun makeTextEntry(): String {
    return makeWrongEntry(code = "@ScreenEntry val itemEntry = SearchRoute.toString()")
}

fun makeNestedEntry(): String {
    return makeWrongEntry(
        code = "object Entries { @ScreenEntry val item = screenEntry<SearchRoute, SearchView, SearchViewModel>() }",
    )
}

fun makeNotScreenEntry(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о пустом наборе экранов.
private fun makeWrongEntry(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*

        $code
    """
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
