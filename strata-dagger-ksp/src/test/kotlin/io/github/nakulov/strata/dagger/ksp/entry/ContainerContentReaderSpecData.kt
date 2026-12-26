package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeSourceCode.
private const val ENTRY_PLACE = "Source1.kt:19"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()"

// Первый экран стека приходит из контракта: без графа приложения такие стеки не создать.
private const val HOME_STACKS_CODE = """
        class HomeStacks @Inject constructor(private val search: SearchContract) : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(search.createRoute())
        }
"""

const val CONTAINER_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.container.createPlainContainerScreen
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
import io.github.nakulov.strata.dagger.screen.RouterFactory
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.OptIn

@Module(includes = [HomeEntryBindings::class])
public object HomeEntryModule

@Module(subcomponents = [HomeEntryComponent::class])
internal object HomeEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: HomeEntryComponent.Factory, stacks: HomeStacks): ScreenFactory<*> = container<HomeRoute>(
    stacksFunction = { route -> stacks.createStartRoutes(route) },
    stackBack = homeEntry.stackBack,
    transitions = homeEntry.transitions,
  ) { route, scope ->
    rememberInjectedScreen(
      key = "search.homeEntry",
      componentSupplier = { components.create() },
      screenFunction = { component -> createPlainContainerScreen(SearchViewModel::class, component.parts()) },
    ).Content(scope)
  }
}

@Subcomponent(modules = [HomeEntryRouterBindings::class])
@ScreenScope
internal interface HomeEntryComponent {
  public fun parts(): ScreenParts<HomeView, SearchViewModel, SearchRouter>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): HomeEntryComponent
  }
}

@Subcomponent
internal interface HomeEntryRouterComponent {
  public fun router(): SearchRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance navigator: Navigator, @BindsInstance logger: StrataScreenLogger): HomeEntryRouterComponent
  }
}

@Module(subcomponents = [HomeEntryRouterComponent::class])
internal object HomeEntryRouterBindings {
  @Provides
  public fun provideRouters(components: HomeEntryRouterComponent.Factory): RouterFactory<SearchRouter> = RouterFactory { navigator, logger -> components.create(navigator, logger).router() }
}
"""

fun makePlainContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        $PLAIN_ENTRY
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

// Данные получает View, а стеки берут маршрут параметром функции.
fun makeParamsContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute(val title: String) : Route
        class HomeParams(val title: String)

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeParams, ParamsView, SearchViewModel>(
            stackBack = StackBack.Close,
            paramsFunction = { route -> HomeParams(route.title) },
        )

        class ParamsView @Inject constructor(
            params: HomeParams,
        ) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
        $HOME_STACKS_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeResultContainer(): String {
    return makeContainerCode(
        code = """
        class PickedItem : NavigationResult
        class HomeRoute : ResultRoute<PickedItem>

        $PLAIN_ENTRY
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeNoNavigationContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        class HomeViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE""",
    )
}

// String без модуля Dagger создать не может: контейнер собирается, только если модуль подключён.
fun makeModulesContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(): String = "title"
        }

        class TitleView @Inject constructor(
            title: String,
        ) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }

        @ScreenEntry(modules = [TitleModule::class])
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, TitleView, SearchViewModel>()
        $HOME_STACKS_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route
        typealias AliasStacks = HomeStacks

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, AliasStacks, HomeView, SearchViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeOtherViewContainer(): String {
    return makeMistakenCode(
        code = """
        class OtherViewState : ViewState
        class HomeView @Inject constructor() : StrataContainerView<OtherViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: OtherViewState, actions: NoActions) = Unit
        }""",
    )
}

fun makeOtherViewContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: HomeView не подходит к SearchViewModel: разные состояния — OtherViewState и SearchViewState",
    )
}

fun makeScopedViewContainer(): String {
    return makeMistakenCode(code = "@ScreenScope $HOME_VIEW_CODE")
}

fun makeScopedViewContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с HomeView: View переживёт поворот и останется со старыми данными",
    )
}

fun makeContainerViewScreen(): String {
    return makeSourceCode(
        code = """@ScreenEntry internal val homeEntry = createScreenEntry<HomeRoute, HomeView, SearchViewModel>()
        class HomeRoute : Route
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeContainerViewScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE:76 Type argument is not within its bounds: type parameter 'V (of fun <R : Route, " +
            "V : StrataView<*, *, *>, VM : StrataViewModel<*, *, *, *>> createScreenEntry)' must be subtype of " +
            "'StrataView<*, *, *>', but actual: 'HomeView'.",
    )
}

private fun makeContainerCode(code: String): String {
    return makeSourceCode(
        code = """
        @Module
        object ContractModule {
            @Provides
            fun provideSearch(): SearchContract = SearchContract { SearchRoute }
        }

        @Component(modules = [HomeEntryModule::class, ContractModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code""",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeMistakenCode(code: String): String {
    return makeSourceCode(
        code = """$PLAIN_ENTRY
        class HomeRoute : Route
        $HOME_STACKS_CODE
        $code
        $VIEW_MODEL_CODE""",
    )
}

private fun makeSourceCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        $code

        fun interface SearchContract : ScreenContract<Unit>
    """
}
