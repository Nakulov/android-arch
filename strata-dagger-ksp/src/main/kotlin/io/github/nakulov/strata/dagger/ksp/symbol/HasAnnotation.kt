package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotated

// name — полное имя аннотации.
internal fun KSAnnotated.hasAnnotation(name: String): Boolean {
    return annotations.map { annotation -> annotation.annotationType }
        .map { reference -> reference.resolve() }
        .map { type -> type.declaration }
        .any { declaration ->
            val qualifiedName = declaration.qualifiedName
            qualifiedName?.asString() == name
        }
}
