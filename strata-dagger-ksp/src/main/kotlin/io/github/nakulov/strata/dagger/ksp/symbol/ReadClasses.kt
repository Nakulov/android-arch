package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName

// Список классов из аргумента name. null — один из классов ещё не найден.
internal fun KSAnnotation.readClasses(name: String): List<ClassName>? {
    val classes = (getArgument(name) as List<*>).map { value -> value as? KSType }
    if (classes.any { type -> type == null || type.isUnresolved() }) return null
    return classes.filterNotNull()
        .map { type -> type.expandAlias() }
        .map { type -> type.toClassName() }
}
