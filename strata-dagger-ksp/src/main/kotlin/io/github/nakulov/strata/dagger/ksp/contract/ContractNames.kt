package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import io.github.nakulov.strata.dagger.ksp.code.createClassName

// Имена созданных классов — из имени функции: `createOrdersContract` → `CreateOrdersContractModule`.
internal class ContractNames(
    function: MemberName,
) {

    val module: ClassName = function.createClassName(suffix = "Module")
    val bindings: ClassName = function.createClassName(suffix = "Bindings")
}
