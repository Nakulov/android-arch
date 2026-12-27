package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Стек с общим объектом и internal-модулем: экран SearchRoute объявлен в нём.
const val STACK_LIBRARY_CODE = """
package search

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import javax.inject.Inject

@StackModules(TitleModule::class)
interface FilterStack : Stack

@Module
internal object TitleModule {
    @Provides
    fun provideTitle(): String = "title"
}

@StackScope
class FilterSession @Inject constructor(lifecycle: StackLifecycle, val title: String)

@ScreenEntry(stack = FilterStack::class)
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

const val TWO_STACKS_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import search.FilterStack
import search.FilterStackModules
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
  FilterStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = mapOf(
        "app.TitleRoute" to listOf("search.FilterStack"),
        "search.SearchRoute" to listOf("io.github.nakulov.strata.dagger.stack.MainStack", "search.FilterStack"),
      )

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }

  @Provides
  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  MainEntryModule::class,
])
@StackScope
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  FilterStackModules::class,
  TitleEntryModule::class,
  SearchEntryModule::class,
])
@StackScope
internal interface FilterStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): FilterStackComponent
  }
}
"""

const val NESTED_STACK_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set

@Module(subcomponents = [
  SearchStacksFilterStackComponent::class,
  MainStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = mapOf(
        "app.TitleRoute" to listOf("app.SearchStacks.Filter"),
      )

  @Provides
  public fun provideSearchStacksFilterStack(components: SearchStacksFilterStackComponent.Factory): StackFactory<SearchStacks.Filter> = StackFactory(SearchStacks.Filter::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  SearchStacksFilterModules::class,
  TitleEntryModule::class,
])
@StackScope
internal interface SearchStacksFilterStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): SearchStacksFilterStackComponent
  }
}

@Subcomponent(modules = [
  NoScreensModule::class,
])
@StackScope
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}
"""

// Строку для TitleView отдаёт только модуль стека: без него приложение не собралось бы.
fun makeNestedStackApp(): String {
    return makeStacksApp(
        functions = "fun getFilterStack(): StackFactory<SearchStacks.Filter>",
        code = """
        object SearchStacks {
            @StackModules(TitleModule::class)
            interface Filter : Stack
        }

        @dagger.Module
        internal object TitleModule {
            @dagger.Provides
            fun provideTitle(): String = "title"
        }

        class TitleView @Inject constructor(val title: String) :
            StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
        object TitleRoute : Route

        @ScreenEntry(stack = SearchStacks.Filter::class)
        internal val titleEntry = createScreenEntry<TitleRoute, TitleView, SearchViewModel>()
        $VIEW_MODEL_CODE""",
    )
}

fun makeSuffixStacksApp(): String {
    return makeStacksApp(
        functions = """
            fun getFilter(): StackFactory<Filter>
            fun getFilterStack(): StackFactory<FilterStack>
        """,
        code = """
        interface Filter : Stack
        interface FilterStack : Stack

        @ScreenEntry(stack = Filter::class)
        internal val shortEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()

        @ScreenEntry(stack = FilterStack::class)
        internal val longEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        $VIEW_MODEL_CODE""",
    )
}

fun makeTwoStacksApp(): String {
    return makeStacksApp(
        functions = "fun getFilterStack(): StackFactory<FilterStack>",
        code = """
        class TitleView @Inject constructor(val session: FilterSession) :
            StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
        object TitleRoute : Route

        @ScreenEntry
        internal val mainEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()

        @ScreenEntry(stack = FilterStack::class)
        internal val titleEntry = createScreenEntry<TitleRoute, TitleView, SearchViewModel>()
        """,
    )
}

fun makeSameNameStacksApp(): String {
    return makeStacksApp(
        functions = """
            fun getFilterStack(): StackFactory<search.FilterStack>
            fun getOwnFilterStack(): StackFactory<app.FilterStack>
        """,
        code = """
        interface FilterStack : Stack

        @ScreenEntry(stack = app.FilterStack::class)
        internal val mainEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

private fun makeStacksApp(code: String, functions: String): String {
    return """
        package app

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import javax.inject.Inject
        import search.*

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getMainStack(): StackFactory<MainStack>
            $functions
        }
        $code
    """
}
