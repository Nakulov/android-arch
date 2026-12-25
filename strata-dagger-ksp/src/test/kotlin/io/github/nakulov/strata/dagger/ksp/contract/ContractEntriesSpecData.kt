package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

const val CONTRACT_LIBRARY_CODE = """
package orders

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract

internal object OrdersRoute : Route

fun interface OrdersContract : ScreenContract<Unit>

@ContractEntry
internal fun createOrdersContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }

// Контракт виден только своему модулю: приложение его подключает, но получить не может.
internal fun interface HiddenContract : ScreenContract<Unit>

@ContractEntry
internal fun createHiddenContract(): HiddenContract = HiddenContract { _ -> OrdersRoute }
"""

const val CONTRACT_MODULE_CODE = """package orders

import dagger.Module
import dagger.Provides

@Module(includes = [CreateOrdersContractBindings::class])
public object CreateOrdersContractModule

@Module
internal object CreateOrdersContractBindings {
  @Provides
  public fun provideContract(): OrdersContract = createOrdersContract()
}
"""

const val CONTRACT_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn
import orders.CreateOrdersContractModule

@ContractIndex(
  module = CreateOrdersContractModule::class,
  contract = "orders.OrdersContract",
  entry = "orders.createOrdersContract",
)
public object orders_CreateOrdersContractModule
"""

const val CONTRACTS_APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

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
import orders.CreateHiddenContractModule
import orders.CreateOrdersContractModule

@Module(
  subcomponents = [MainStackComponent::class],
  includes = [
    CreateItemContractModule::class,
    CreateHiddenContractModule::class,
    CreateOrdersContractModule::class,
  ],
)
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory { StrataStack(components.create().screens()) }
}

@Subcomponent(modules = [
  NoScreensModule::class,
])
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainStackComponent
  }
}
"""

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

// Причина — первой: сообщение Dagger о ненайденном StrataAppModule — только её следствие.
fun makeMissingContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:18: Тип контракта не найден, поэтому StrataAppModule не создан",
        "e: [ksp] ComponentProcessingStep was unable to process 'app.AppComponent' because 'StrataAppModule' " +
            "could not be resolved.",
    )
}

fun makeInputContract(): String {
    return makeContractComponent(
        contract = "ItemContract",
        code = """
        class ItemInput(val id: Long)
        class ItemDetailsRoute(val id: Long) : Route
        fun interface ItemContract : ScreenContract<ItemInput>

        @ContractEntry
        internal fun createItemContract(): ItemContract = ItemContract { input -> ItemDetailsRoute(input.id) }
        """,
    )
}

fun makeResultContract(): String {
    return makeContractComponent(
        contract = "PickerContract",
        code = """
        class PickedItem : NavigationResult
        object PickerRoute : ResultRoute<PickedItem>
        fun interface PickerContract : ResultScreenContract<Unit, PickedItem>

        @ContractEntry
        internal fun createItemContract(): PickerContract = PickerContract { _ -> PickerRoute }
        """,
    )
}

fun makeBareContract(): String {
    return makeContractComponent(
        contract = "ScreenContract<String>",
        code = """
        @ContractEntry
        internal fun createItemContract(): ScreenContract<String> = ScreenContract { _ -> ItemRoute }
        """,
    )
}

fun makeAliasContract(): String {
    return makeContractComponent(
        contract = "ItemContract",
        code = """
        fun interface ItemContract : ScreenContract<Unit>
        typealias AliasContract = ItemContract

        @ContractEntry
        internal fun createItemContract(): AliasContract = ItemContract { _ -> ItemRoute }
        """,
    )
}

fun makeGeneratedContract(): String {
    return makeContractComponent(
        contract = "search.GeneratedContract",
        code = """
        @ContractEntry
        internal fun createItemContract(): search.GeneratedContract = search.GeneratedContract { _ -> ItemRoute }
        """,
    )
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

// Модуль контракта подключён руками: компонент проверяет, что Dagger отдаёт контракт нужного типа.
private fun makeContractComponent(contract: String, code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*

        object ItemRoute : Route

        @Component(modules = [CreateItemContractModule::class])
        interface ContractComponent {
            fun getContract(): $contract
        }
        $code
    """
}
