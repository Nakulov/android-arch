package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotation

// Значение аргумента name; не указан — значение по умолчанию.
internal fun KSAnnotation.getArgument(name: String): Any? {
    val argument = arguments.first { argument ->
        val argumentName = argument.name
        argumentName?.asString() == name
    }
    return argument.value
}
