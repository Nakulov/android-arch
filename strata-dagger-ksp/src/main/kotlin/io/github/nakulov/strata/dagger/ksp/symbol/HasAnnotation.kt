package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotated

// name — полное имя аннотации.
internal fun KSAnnotated.hasAnnotation(name: String): Boolean {
    return findAnnotation(name) != null
}
