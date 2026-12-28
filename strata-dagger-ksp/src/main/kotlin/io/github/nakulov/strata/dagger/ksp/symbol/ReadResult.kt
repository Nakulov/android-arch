package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType

// Тип результата функции базового класса, увиденный из типа-наследника heir.
internal fun readResult(
    base: KSClassDeclaration,
    name: String,
    heir: KSType,
): KSType {
    val function = base.getFunction(name, heir)
    return requireNotNull(function.returnType)
}
