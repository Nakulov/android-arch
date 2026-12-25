package io.github.nakulov.strata.dagger.ksp.contract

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
