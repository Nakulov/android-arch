package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ENTRY_PLACE = "Source0.kt:9"
private const val RESULT = "OrdersContract = OrdersContract { _ -> OrdersRoute }"

fun makeTextContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(): String = \"\"")
}

fun makeUnitContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract() = Unit")
}

fun makeParameterContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(tab: Int): $RESULT")
}

fun makeGenericContract(): String {
    return makeContractCode(function = "@ContractEntry fun <T> createOrdersContract(): $RESULT")
}

fun makeExtensionContract(): String {
    return makeContractCode(function = "@ContractEntry fun String.createOrdersContract(): $RESULT")
}

fun makeNestedContract(): String {
    return makeContractCode(function = "object Contracts { @ContractEntry fun createOrdersContract(): $RESULT }")
}

fun makeNullableContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(): OrdersContract? = null")
}

fun makeNullableAliasContract(): String {
    return makeContractCode(
        function = """@ContractEntry fun createOrdersContract(): OptionalContract = null
        typealias OptionalContract = OrdersContract?""",
    )
}

fun makeNotContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: @ContractEntry ставится на функцию верхнего уровня без параметров с результатом ScreenContract",
    )
}

fun makePrivateContract(): String {
    return makeContractCode(function = "@ContractEntry private fun createOrdersContract(): $RESULT")
}

fun makePrivateContractError(): List<String> {
    return listOf(COMPILATION_ERROR, "$ENTRY_PLACE: Контракт не может быть private: сделай его internal")
}

private fun makeContractCode(function: String): String {
    return """
        package orders

        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.contract.ScreenContract

        object OrdersRoute : Route
        fun interface OrdersContract : ScreenContract<Unit>
        $function
    """
}
