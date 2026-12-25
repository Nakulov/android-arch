package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType

// Имя класса без пакета — для текста ошибок.
internal fun KSType.getShortName(): String {
    return declaration.simpleName
        .asString()
}
