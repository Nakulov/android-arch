package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

const val LIBRARY_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*

@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
"""

const val APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StrataStack
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.collections.Set
import search.SearchEntryModule

@Module(subcomponents = [MainStackComponent::class])
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory { StrataStack(components.create().screens()) }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  HistoryEntryModule::class,
  SearchEntryModule::class,
])
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainStackComponent
  }
}
"""

const val EMPTY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun mainStack(): StackFactory<MainStack>
}
"""

// Без StrataAppModule в modules: иначе к ошибке плагина добавилась бы ошибка Dagger о ненайденном модуле.
const val BARE_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent
"""

const val TWO_APPS_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent

@StrataApp
@Component
interface OtherAppComponent
"""

const val EXISTING_MODULE_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

object StrataAppModule

@StrataApp
@Component
interface AppComponent
"""

// Основной код приложения: его StrataAppModule уже создан, а @StrataApp стоит ещё и в тестах того же пакета.
const val MAIN_CODE = """
package app

internal object StrataAppModule
"""

fun makeOwnEntryApp(): String {
    return makeAppCode(
        code = "@ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()",
    )
}

fun makeGeneratedRouterApp(): String {
    return makeAppCode(
        code = """
            class HistoryViewModel @Inject constructor() :
                StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                    features = emptyList(),
                    eventClass = NoEvents::class,
                ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, HistoryViewModel>()
        """,
    )
}

// Ошибка Dagger о нехватке ScreenFactory здесь значила бы, что компонент стека не видит экран приложения.
fun makeHandMadeScreenApp(): String {
    return makeAppCode(
        appModules = "StrataAppModule::class, HandMadeModule::class",
        code = """
            @Module
            object HandMadeModule {
                @Provides
                @IntoSet
                fun provideHistory(): ScreenFactory<*> = screen<HistoryRoute> { _ -> }
            }
        """,
    )
}

fun makeMissingTypeApp(): String {
    return makeAppCode(
        code = "@ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, MissingViewModel>()",
    )
}

fun makeMissingPluginOptions(): Map<String, String> {
    return mapOf("strata.dagger.appPlugin" to "missing")
}

fun makeAppModuleExists(line: Int): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:$line: StrataAppModule в этом пакете уже есть: перенеси компонент с @StrataApp в другой пакет",
    )
}

// Причина — первой: сообщение Dagger о ненайденном StrataAppModule — только её следствие.
fun makeMissingType(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:28: Тип в объявлении экрана не найден, поэтому StrataAppModule не создан",
        "e: [ksp] ComponentProcessingStep was unable to process 'app.AppComponent' because 'StrataAppModule' " +
            "could not be resolved.",
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}

private fun makeAppCode(code: String, appModules: String = "StrataAppModule::class"): String {
    return """
        package app

        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import dagger.multibindings.IntoSet
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        import search.*

        object HistoryRoute : Route

        @StrataApp
        @Component(modules = [$appModules])
        interface AppComponent {
            fun mainStack(): StackFactory<MainStack>
        }

        $code
    """
}
