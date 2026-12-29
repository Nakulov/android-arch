package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.strata.dagger.ksp.ACTIVITY_BASE
import io.github.nakulov.strata.dagger.ksp.ACTIVITY_PLACE
import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.START_ROUTE
import io.github.nakulov.strata.dagger.ksp.makeActivityPartsCode

const val FULL_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityComponent
import io.github.nakulov.strata.dagger.activity.ActivityComponentFactory
import io.github.nakulov.strata.dagger.activity.ActivityRouterFactory
import io.github.nakulov.strata.dagger.activity.ActivityViewFactory
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot
import kotlin.OptIn

@Module(includes = [MainActivityEntryBindings::class])
public object MainActivityEntryModule

@Module(subcomponents = [MainActivityEntryComponent::class])
internal object MainActivityEntryBindings {
  @Provides
  @IntoMap
  @ClassKey(MainActivity::class)
  public fun provideFactory(components: MainActivityEntryComponent.Factory): ActivityComponentFactory = ActivityComponentFactory { params -> components.create(params as MainParams) }
}

@Subcomponent(modules = [MainActivityPartsEntryBindings::class, TitleModule::class])
@ScreenScope
internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, MainRouter, MainActivity> {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance params: MainParams): MainActivityEntryComponent
  }
}

@Module(subcomponents = [MainActivityRouterEntryComponent::class, MainActivityViewEntryComponent::class])
internal object MainActivityPartsEntryBindings {
  @Provides
  public fun provideRouters(components: MainActivityRouterEntryComponent.Factory): ActivityRouterFactory<MainRouter> = ActivityRouterFactory { holder, closer, logger -> components.create(holder, closer, logger).router() }

  @Provides
  public fun provideViews(components: MainActivityViewEntryComponent.Factory): ActivityViewFactory<MainView> = ActivityViewFactory { stack -> components.create(stack).view() }
}

@Subcomponent
internal interface MainActivityRouterEntryComponent {
  public fun router(): MainRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(
      @BindsInstance holder: NavigationHolder,
      @BindsInstance closer: ActivityCloser,
      @BindsInstance logger: StrataScreenLogger,
    ): MainActivityRouterEntryComponent
  }
}

@Subcomponent
internal interface MainActivityViewEntryComponent {
  public fun view(): MainView

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance stack: StackSlot): MainActivityViewEntryComponent
  }
}
"""

const val PLAIN_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityComponent
import io.github.nakulov.strata.dagger.activity.ActivityComponentFactory
import io.github.nakulov.strata.dagger.activity.ActivityRouterFactory
import io.github.nakulov.strata.dagger.activity.ActivityViewFactory
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StackSlot
import kotlin.OptIn

@Module(includes = [MainActivityEntryBindings::class])
public object MainActivityEntryModule

@Module(subcomponents = [MainActivityEntryComponent::class])
internal object MainActivityEntryBindings {
  @Provides
  @IntoMap
  @ClassKey(MainActivity::class)
  public fun provideFactory(components: MainActivityEntryComponent.Factory): ActivityComponentFactory = ActivityComponentFactory { _ -> components.create() }
}

@Subcomponent(modules = [MainActivityPartsEntryBindings::class])
@ScreenScope
internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, NoNavigationRouter, MainActivity> {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainActivityEntryComponent
  }
}

@Module(subcomponents = [MainActivityViewEntryComponent::class])
internal object MainActivityPartsEntryBindings {
  @Provides
  public fun provideRouters(): ActivityRouterFactory<NoNavigationRouter> = ActivityRouterFactory { _, _, logger -> NoNavigationRouter(logger) }

  @Provides
  public fun provideViews(components: MainActivityViewEntryComponent.Factory): ActivityViewFactory<MainView> = ActivityViewFactory { stack -> components.create(stack).view() }
}

@Subcomponent
internal interface MainActivityViewEntryComponent {
  public fun view(): MainView

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance stack: StackSlot): MainActivityViewEntryComponent
  }
}
"""

const val ACTIVITY_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import kotlin.OptIn
import search.MainActivityEntryModule

@ActivityIndex(
  module = MainActivityEntryModule::class,
  activity = "search.MainActivity",
  stack = MainStack::class,
  uses = ["search.MainViewModel"],
)
public object search_MainActivityEntryModule
"""

const val NESTED_ACTIVITY_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import kotlin.OptIn
import search.MainActivityEntryModule

@ActivityIndex(
  module = MainActivityEntryModule::class,
  activity = "search.Main${'$'}{'${'$'}'}Activity",
  stack = MainStack::class,
  uses = ["search.MainViewModel"],
)
public object search_MainActivityEntryModule
"""

private const val CREATE_PARAMS =
    "override fun createParams(intent: Intent): MainParams = MainParams(intent.dataString.orEmpty())"

// Данные Activity просят ViewModel, Router и View: без них граф не собрался бы.
private const val FULL_PARTS = """
        class MainParams(val query: String)

        class MainRouter @Inject constructor(
            holder: NavigationHolder,
            closer: ActivityCloser,
            logger: StrataScreenLogger,
            params: MainParams,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        class MainView @Inject constructor(
            private val stack: StackSlot,
            params: MainParams,
            title: String,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }

        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(params: MainParams): String = params.query
        }"""

fun makeFullActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        @ActivityEntry(modules = [TitleModule::class])
        internal class MainActivity : $ACTIVITY_BASE {
            $START_ROUTE
            @Inject
            lateinit var title: String
            $CREATE_PARAMS
        }""",
    )
}

fun makePlainActivity(): String {
    return makeActivityCode(
        router = "NoNavigationRouter",
        code = """
        class MainView @Inject constructor(
            private val stack: StackSlot,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }

        @ActivityEntry
        class MainActivity :
            InjectedActivity<SearchViewState, NoEvents, NoActions, NoNavigationRouter, MainView, MainViewModel>(
                MainViewModel::class,
            ) {
            $START_ROUTE
        }""",
    )
}

fun makeInheritedActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        typealias MainModel = MainViewModel

        abstract class ParamsActivity<P : Any, V : StrataView<SearchViewState, NoEvents, NoActions>> :
            InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, V, MainModel>(MainModel::class) {
            $START_ROUTE
            abstract override fun createParams(intent: Intent): P
        }

        abstract class QueryActivity : ParamsActivity<MainParams, MainView>() {
            @Inject
            lateinit var title: String
            $CREATE_PARAMS
        }

        @ActivityEntry(modules = [TitleModule::class])
        class MainActivity : QueryActivity()""",
    )
}

// Своя createParams стоит раньше переопределённой: по одному имени процессор взял бы её.
fun makeOverloadedActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        @ActivityEntry(modules = [TitleModule::class])
        class MainActivity : $ACTIVITY_BASE {
            $START_ROUTE
            private fun createParams(query: String): String = query
            $CREATE_PARAMS
        }""",
    )
}

// Созданный модуль называется так же, как у Activity верхнего уровня: имя — из всех вложенных классов.
fun makeNestedActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        object Main {
            @ActivityEntry(modules = [TitleModule::class])
            class Activity : $ACTIVITY_BASE {
                $START_ROUTE
                $CREATE_PARAMS
            }
        }""",
    )
}

// GeneratedState создаёт другой процессор: на первом проходе типа ещё нет.
fun makeGeneratedParams(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        @ActivityEntry(modules = [TitleModule::class, StateModule::class])
        class MainActivity : $ACTIVITY_BASE {
            $START_ROUTE
            override fun createParams(intent: Intent): GeneratedState = GeneratedState()
        }

        @Module
        internal object StateModule {
            @Provides
            fun provideParams(state: GeneratedState): MainParams = MainParams(state.toString())
        }""",
    )
}

fun makeForgottenActivity(): String {
    return makeActivityPartsCode(code = "class MainActivity : $ACTIVITY_BASE { $START_ROUTE }")
}

fun makeForgottenActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Добавь @ActivityEntry классу MainActivity: части Activity создаёт Dagger",
    )
}

fun makeBaseActivity(): String {
    return makeActivityPartsCode(code = "abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makePlainAndroidActivity(): String {
    return makeActivityPartsCode(code = "class AboutActivity : android.app.Activity()")
}

// Компонент стека здесь — сам корень: приложение с @StrataApp этой спеке не нужно.
private fun makeActivityCode(router: String, code: String): String {
    return """
        @file:OptIn(io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi::class)

        package search

        import android.content.Intent
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.holder.NavigationHolder
        import io.github.nakulov.strata.screen.host.ActivityCloser
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow

        @StackScope
        @Component(modules = [NoScreensModule::class, MainActivityEntryModule::class])
        interface TestStackComponent : ActivityStackComponent

        class MainViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, $router>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        $code
    """
}
