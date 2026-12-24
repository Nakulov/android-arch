package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias

// Тип, записанный через typealias, сам не класс: его объявление — псевдоним.
internal fun KSType.expandAlias(): KSType {
    val alias = declaration as? KSTypeAlias ?: return this
    return alias.type
        .resolve()
        .expandAlias()
}
