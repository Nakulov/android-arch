package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val SEARCH_MODULE = "SearchEntryModule::class"
private const val SEARCH_ROUTER = "SearchRouter"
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
        module = "ItemEntryModule::class",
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
            params = { route -> ItemParams(route.id) },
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
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, $SEARCH_ROUTER, AliasViewModel>(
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

private fun makeItemScreen(router: String): String {
    return makeScreenCode(
        module = "ItemEntryModule::class",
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
