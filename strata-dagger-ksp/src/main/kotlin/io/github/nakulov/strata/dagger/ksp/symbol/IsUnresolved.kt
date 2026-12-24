package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType

// Сам тип или один из его параметров ещё не найден: его может создать другой процессор.
internal fun KSType.isUnresolved(): Boolean {
    val expanded = expandAlias()
    return expanded.isError || expanded.arguments
        .mapNotNull { argument -> argument.type }
        .any { argumentType ->
            argumentType.resolve()
                .isUnresolved()
        }
}
