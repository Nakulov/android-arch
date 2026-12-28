package io.github.nakulov.strata.dagger.ksp.code

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val ACTIVITIES_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.ActivityStackComponent
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import search.FilterActivityEntryModule
import search.FilterStack
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
  FilterStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = mapOf(
        "search.SearchRoute" to listOf("search.FilterStack"),
      )

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideActivityFactories(mainStack: StackFactory<MainStack>, filterStack: StackFactory<FilterStack>): ActivityFactories = ActivityFactories(mapOf(
    "app.MainActivity" to mainStack,
    "search.FilterActivity" to filterStack,
  ))
}

@Subcomponent(modules = [
  NoScreensModule::class,
  MainActivityEntryModule::class,
])
@StackScope
internal interface MainStackComponent : ActivityStackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  SearchEntryModule::class,
  FilterActivityEntryModule::class,
])
@StackScope
internal interface FilterStackComponent : ActivityStackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): FilterStackComponent
  }
}
"""

const val NESTED_ACTIVITY_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.ActivityStackComponent
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map

@Module(subcomponents = [
  MainStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = emptyMap()

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideActivityFactories(mainStack: StackFactory<MainStack>): ActivityFactories = ActivityFactories(mapOf(
    "app.Launch${'$'}{'${'$'}'}MainActivity" to mainStack,
  ))
}

@Subcomponent(modules = [
  NoScreensModule::class,
  LaunchMainActivityEntryModule::class,
])
@StackScope
internal interface MainStackComponent : ActivityStackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}
"""

const val NO_ACTIVITIES_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackComponent
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map

@Module(subcomponents = [
  MainStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = emptyMap()

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideActivityFactories(): ActivityFactories = ActivityFactories(emptyMap())
}

@Subcomponent(modules = [
  NoScreensModule::class,
])
@StackScope
internal interface MainStackComponent : StackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}
"""

private const val APP_COMPONENT_CODE = """
        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getActivityFactories(): ActivityFactories
        }"""

private const val ACTIVITY_IMPORTS = """
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow"""

private const val ACTIVITY_VIEW_CODE = """
        class ActivityView @Inject constructor(
            private val stack: StackSlot,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }"""

fun makeActivityLibrary(): String {
    return """
        package search

        $ACTIVITY_IMPORTS

        interface FilterStack : Stack

        @ScreenEntry(stack = FilterStack::class)
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        $VIEW_MODEL_CODE
        $ACTIVITY_VIEW_CODE
        ${makeViewModelCode(name = "FilterViewModel")}
        ${makeViewModelCode(name = "MainViewModel")}
        ${makeActivityClass(name = "Filter", annotation = "@ActivityEntry(stack = FilterStack::class)")}
    """
}

fun makeActivitiesApp(): String {
    return """
        package app

        $ACTIVITY_IMPORTS
        import search.*

        $APP_COMPONENT_CODE
        ${makeActivityClass(name = "Main", annotation = "@ActivityEntry")}
    """
}

fun makeNestedActivityApp(): String {
    return """
        package app

        $ACTIVITY_IMPORTS
        import search.*

        $APP_COMPONENT_CODE
        $ACTIVITY_VIEW_CODE
        ${makeViewModelCode(name = "MainViewModel")}

        object Launch {
            ${makeActivityClass(name = "Main", annotation = "@ActivityEntry")}
        }
    """
}

fun makeNoActivitiesApp(): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp

        $APP_COMPONENT_CODE
    """
}

private fun makeViewModelCode(name: String): String {
    return """
        class $name @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }"""
}

private fun makeActivityClass(name: String, annotation: String): String {
    val viewModel = "${name}ViewModel"
    return """
        $annotation
        internal class ${name}Activity :
            InjectedActivity<SearchViewState, NoEvents, NoActions, NoNavigationRouter, ActivityView, $viewModel>(
                $viewModel::class,
            ) {
            override val startRoute: Route = SearchRoute
        }"""
}
