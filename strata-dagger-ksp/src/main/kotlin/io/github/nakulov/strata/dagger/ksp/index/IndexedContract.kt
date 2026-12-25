package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
import io.github.nakulov.strata.dagger.ksp.duplicate.DeclaredKind

// Контракт, каким его знает указатель: модуль Dagger, полный тип контракта и имя функции, которая его создаёт.
internal data class IndexedContract(
    val module: ClassName,
    val contract: String,
    val entry: String,
) {

    val declared: Declared
        get() = Declared(
            kind = DeclaredKind.CONTRACT,
            name = contract,
            entry = entry,
        )
}
