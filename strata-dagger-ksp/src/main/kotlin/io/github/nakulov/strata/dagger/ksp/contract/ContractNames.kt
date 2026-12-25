package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Имена созданных классов — из имени функции: `createOrdersContract` → `CreateOrdersContractModule`.
internal class ContractNames(
    private val function: MemberName,
) {

    val module = ClassName(function.packageName, "${prefix}Module")
    val bindings = ClassName(function.packageName, "${prefix}Bindings")

    // Без поля хранения: свойства выше читают prefix уже при инициализации.
    private val prefix: String
        get() = function.simpleName
            .replaceFirstChar { char -> char.uppercase() }
}
