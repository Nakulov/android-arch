package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation

// name — полное имя аннотации.
internal fun KSAnnotated.findAnnotation(name: String): KSAnnotation? {
    return annotations.firstOrNull { annotation ->
        val type = annotation.annotationType
            .resolve()
        val qualifiedName = type.declaration
            .qualifiedName
        qualifiedName?.asString() == name
    }
}
