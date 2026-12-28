package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.ACTIVITY_BASE
import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.START_ROUTE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE
import io.github.nakulov.strata.dagger.ksp.makeActivityPartsCode

private const val MODULES_REPEAT_TEXT =
    "Маршрут search.SearchRoute объявлен в MainStack дважды: promo.promoEntry и search.searchEntry. " +
        "Оставь одно объявление"

// Только следствие ненайденного типа, поэтому в ожидаемых ошибках стоит после причины.
private const val APP_MODULE_UNRESOLVED_TEXT =
    "e: [ksp] ComponentProcessingStep was unable to process 'app.AppComponent' because 'StrataAppModule' " +
        "could not be resolved."

const val LIBRARY_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*

@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

const val PROMO_CODE = """
package promo

import io.github.nakulov.strata.dagger.entry.*
import search.*

@ScreenEntry internal val promoEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
"""

const val CONTRACT_CODE = """
package orders

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract

object OrdersRoute : Route

fun interface OrdersContract : ScreenContract<Unit>

@ContractEntry internal fun createOrdersContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }
"""

const val PROMO_CONTRACT_CODE = """
package promo

import io.github.nakulov.strata.dagger.contract.ContractEntry
import orders.*

@ContractEntry internal fun createPromoContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }
"""

const val APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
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
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = mapOf(
        "app.HistoryRoute" to listOf("io.github.nakulov.strata.dagger.stack.MainStack"),
        "search.SearchRoute" to listOf("io.github.nakulov.strata.dagger.stack.MainStack"),
      )

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  HistoryEntryModule::class,
  SearchEntryModule::class,
])
@StackScope
internal interface MainStackComponent : StackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}
"""

const val CONTRACTS_APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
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
import orders.CreateHiddenContractModule
import orders.CreateOrdersContractModule

@Module(
  subcomponents = [
    MainStackComponent::class,
  ],
  includes = [
    CreateItemContractModule::class,
    CreateHiddenContractModule::class,
    CreateOrdersContractModule::class,
  ],
)
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = emptyMap()

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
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

const val EMPTY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun getMainStack(): StackFactory<MainStack>
}
"""

const val OTHER_PACKAGE_APP_CODE = """
package admin

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AdminComponent {
    fun getMainStack(): StackFactory<MainStack>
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

const val OTHER_PACKAGE_BARE_APP_CODE = """
package admin

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AdminComponent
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
        code = """@ScreenEntry internal val historyEntry = createScreenEntry<HistoryRoute, SearchView, SearchViewModel>()
        """,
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

            @ScreenEntry internal val historyEntry = createScreenEntry<HistoryRoute, SearchView, HistoryViewModel>()
        """,
    )
}

fun makeMissingTypeApp(): String {
    return makeAppCode(
        code = """@ScreenEntry internal val historyEntry = createScreenEntry<HistoryRoute, SearchView, MissingViewModel>()
        """,
    )
}

fun makeContractsApp(): String {
    return makeContractApp(
        contract = "orders.OrdersContract",
        code = """
        fun interface ItemContract : ScreenContract<Unit>

        @ContractEntry
        internal fun createItemContract(): ItemContract = ItemContract { _ -> ItemRoute }
        """,
    )
}

fun makeGeneratedContractApp(): String {
    return makeContractApp(
        contract = "search.GeneratedContract",
        code = """
        @ContractEntry
        internal fun createItemContract(): search.GeneratedContract = search.GeneratedContract { _ -> ItemRoute }
        """,
    )
}

fun makeMissingContractApp(): String {
    return makeContractApp(
        contract = "Any",
        code = """
        @ContractEntry
        internal fun createItemContract(): MissingContract = MissingContract { _ -> ItemRoute }
        """,
    )
}

fun makeMissingStackModuleApp(): String {
    return makeAppCode(
        code = """@StackModules(MissingModule::class)
        interface FilterStack : Stack
        """,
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

fun makeMissingType(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:24: Тип в объявлении экрана не найден, поэтому StrataAppModule не создан",
        APP_MODULE_UNRESOLVED_TEXT,
    )
}

fun makeMissingContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:18: Тип контракта не найден, поэтому StrataAppModule не создан",
        APP_MODULE_UNRESOLVED_TEXT,
    )
}

fun makeMissingStackModule(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:25: Модуль из @StackModules не найден, поэтому StrataAppModule не создан",
        APP_MODULE_UNRESOLVED_TEXT,
    )
}

// Без StrataAppModule в modules: иначе добавилась бы ошибка Dagger о ненайденном модуле.
fun makeEmptyStackActivityApp(): String {
    return makeActivityPartsCode(
        code = """@StrataApp
        @Component
        interface AppComponent

        @ActivityEntry(stack = FilterStack::class)
        class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        interface FilterStack : Stack""",
    )
}

fun makeEmptyStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:20: В FilterStack нет экранов: добавь @ScreenEntry(stack = FilterStack::class) или подключи " +
            "модуль с ними",
    )
}

fun makeModulesRepeat(): List<String> {
    return listOf(COMPILATION_ERROR, "Source0.kt:8: $MODULES_REPEAT_TEXT")
}

fun makeOneOfAppsRepeat(): List<List<String>> {
    return listOf(makeModulesRepeat(), listOf(COMPILATION_ERROR, "Source1.kt:8: $MODULES_REPEAT_TEXT"))
}

fun makeRepeatedRouteApp(): String {
    return makeBareEntryApp(
        code = "@ScreenEntry internal val homeEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makeRepeatedRoute(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Маршрут search.SearchRoute объявлен в MainStack дважды: app.homeEntry и search.searchEntry. " +
            "Оставь одно объявление",
    )
}

fun makeRepeatedStackApp(): String {
    return makeBareEntryApp(
        code = """@ScreenEntry(stack = FilterStack::class)
        internal val homeEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeRepeatedStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Маршрут search.SearchRoute объявлен в FilterStack дважды: app.homeEntry и " +
            "search.searchEntry. Оставь одно объявление",
    )
}

fun makeThreeRepeats(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Маршрут search.SearchRoute объявлен в MainStack несколько раз: app.homeEntry, " +
            "promo.promoEntry, search.searchEntry. Оставь одно объявление",
    )
}

fun makeOwnRepeatApp(): String {
    return makeBareEntryApp(
        code = """object HistoryRoute : Route
        @ScreenEntry internal val historyEntry = createScreenEntry<HistoryRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val recentEntry = createScreenEntry<HistoryRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeOwnRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:15: Маршрут app.HistoryRoute объявлен в MainStack дважды: app.historyEntry и app.recentEntry. " +
            "Оставь одно объявление",
    )
}

fun makeContractRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Контракт orders.OrdersContract объявлен дважды: orders.createOrdersContract и " +
            "promo.createPromoContract. Оставь одно объявление",
    )
}

fun makeRepeatedContractApp(): String {
    return makeBareContractApp(
        code = "@ContractEntry internal fun createHomeContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }",
    )
}

fun makeRepeatedContract(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Контракт orders.OrdersContract объявлен дважды: app.createHomeContract и " +
            "orders.createOrdersContract. Оставь одно объявление",
    )
}

fun makeOwnContractRepeatApp(): String {
    return makeBareContractApp(
        code = """fun interface ItemContract : ScreenContract<Unit>
        @ContractEntry internal fun createItemContract(): ItemContract = ItemContract { _ -> OrdersRoute }
        @ContractEntry internal fun createRecentContract(): ItemContract = ItemContract { _ -> OrdersRoute }
        """,
    )
}

fun makeOwnContractRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:15: Контракт app.ItemContract объявлен дважды: app.createItemContract и " +
            "app.createRecentContract. Оставь одно объявление",
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}

// Без StrataAppModule в modules, как BARE_APP_CODE: к ошибке маршрута не добавляются ошибки Dagger.
private fun makeBareEntryApp(code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.navigation.Route
        import search.*

        @StrataApp
        @Component
        interface AppComponent

        $code
    """
}

// Без StrataAppModule в modules, как BARE_APP_CODE: к ошибке контракта не добавляются ошибки Dagger.
private fun makeBareContractApp(code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.contract.ScreenContract
        import orders.*

        @StrataApp
        @Component
        interface AppComponent

        $code
    """
}

// Приложение: модули контрактов StrataAppModule подключает сам.
private fun makeContractApp(contract: String, code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*

        object ItemRoute : Route

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getContract(): $contract
        }
        $code
    """
}

private fun makeAppCode(code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        import search.*

        object HistoryRoute : Route

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getMainStack(): StackFactory<MainStack>
        }

        $code
    """
}
