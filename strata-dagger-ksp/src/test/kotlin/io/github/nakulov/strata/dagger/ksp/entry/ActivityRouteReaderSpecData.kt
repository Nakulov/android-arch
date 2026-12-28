package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val PLAIN_DECLARATION = "createActivityRouteEntry<ExternalRoute>(intentFunction = { _, _ -> Intent() })"
private const val IMPORTS = """
package search

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import dagger.Component
import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject
"""
private const val APP_CODE = """
@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun stackFactory(): StackFactory<MainStack>
}
"""
private const val PLAIN_ROUTE_CODE = """
data object ExternalRoute : Route
"""

const val PLAIN_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.activity
import kotlin.OptIn

@Module(includes = [ExternalEntryBindings::class])
public object ExternalEntryModule

@Module
internal object ExternalEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(): ScreenFactory<*> = activity<ExternalRoute>(externalEntry.intentFunction)
}
"""

const val RESULT_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.activity
import kotlin.OptIn

@Module(includes = [ExternalEntryBindings::class])
public object ExternalEntryModule

@Module(subcomponents = [ExternalEntryComponent::class])
internal object ExternalEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: ExternalEntryComponent.Factory): ScreenFactory<*> = activity<ExternalRoute, Answer>(components.create().contract())
}

@Subcomponent(modules = [ParserModule::class])
internal interface ExternalEntryComponent {
  public fun contract(): ExternalContract

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): ExternalEntryComponent
  }
}
"""

fun makePlainActivityRoute(): String {
    return IMPORTS + APP_CODE + PLAIN_ROUTE_CODE + "@ScreenEntry internal val externalEntry = $PLAIN_DECLARATION"
}

// Модуль контракта — из modules объявления: его видит только созданный компонент контракта.
fun makeResultActivityRoute(): String {
    return IMPORTS + APP_CODE + """
        data class Answer(val text: String) : NavigationResult

        data object ExternalRoute : ResultRoute<Answer>

        class Parser(val prefix: String)

        @Module
        internal object ParserModule {
            @Provides
            fun provideParser(): Parser = Parser(prefix = "")
        }

        class ExternalContract @Inject constructor(
            private val parser: Parser,
        ) : ActivityResultContract<ExternalRoute, Answer>() {
            override fun createIntent(context: Context, input: ExternalRoute): Intent = Intent()
            override fun parseResult(resultCode: Int, intent: Intent?): Answer = Answer(parser.prefix)
        }

        @ScreenEntry(modules = [ParserModule::class])
        internal val externalEntry = createActivityRouteEntry<ExternalRoute, Answer, ExternalContract>()
    """
}

fun makePrivateActivityRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + "@ScreenEntry private val externalEntry = $PLAIN_DECLARATION"
}

fun makeUselessModulesRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + """
        @Module
        internal object UselessModule

        @ScreenEntry(modules = [UselessModule::class])
        internal val externalEntry = $PLAIN_DECLARATION
    """
}

fun makeNestedActivityRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + """
        object Entries {
            @ScreenEntry
            internal val externalEntry = $PLAIN_DECLARATION
        }
    """
}

fun makePrivateActivityRouteMessages(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:20: Объявление экрана не может быть private: сделай его internal")
}

fun makeUselessModulesMessages(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:25: Убери modules: маршруту в Activity без результата Dagger ничего не создаёт",
    )
}

fun makeNestedActivityRouteMessages(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:23: @ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт функция " +
            "объявления экрана, например createScreenEntry<…>(…)",
    )
}
