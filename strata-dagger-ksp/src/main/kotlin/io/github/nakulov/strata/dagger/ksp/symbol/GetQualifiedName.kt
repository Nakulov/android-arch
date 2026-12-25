package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType

// Полное имя класса — для сравнения с именами Strata: процессор не зависит от библиотеки.
internal fun KSType.getQualifiedName(): String? {
    return declaration.qualifiedName
        ?.asString()
}
