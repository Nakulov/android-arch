package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Стек с общим объектом: экран SearchRoute объявлен в нём.
const val STACK_LIBRARY_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import javax.inject.Inject

interface FilterStack : Stack

@StackScope
class FilterSession @Inject constructor(lifecycle: StackLifecycle)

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
import kotlin.collections.Set
import search.FilterStack
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
  FilterStackComponent::class,
])
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { lifecycle -> components.create(lifecycle).screens() }

  @Provides
  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class) { lifecycle -> components.create(lifecycle).screens() }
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

fun makeTwoStacksApp(): String {
    return makeStacksApp(
        functions = "fun getFilterStack(): StackFactory<FilterStack>",
        code = """
        class TitleView @Inject constructor(val session: FilterSession) :
            StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
        object MainRoute : Route
        object TitleRoute : Route

        @ScreenEntry
        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()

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
        object MainRoute : Route

        @ScreenEntry(stack = app.FilterStack::class)
        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()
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
