package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.getDeclaredFunctions
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunction
import com.google.devtools.ksp.symbol.KSType

// Функция самого базового класса, увиденная из типа-наследника heir: его параметры типа подставляет KSP.
internal fun KSClassDeclaration.getFunction(name: String, heir: KSType): KSFunction {
    return getDeclaredFunctions().first { function ->
        val simpleName = function.simpleName
        simpleName.asString() == name
    }
        .asMemberOf(heir)
}
