package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.symbol.KSClassDeclaration

// Dagger принимает обе аннотации.
private const val JAVAX_INJECT = "javax.inject.Inject"
private const val JAKARTA_INJECT = "jakarta.inject.Inject"

// Класс создаёт Dagger: на одном из конструкторов есть @Inject.
internal fun KSClassDeclaration.isInjected(): Boolean {
    return getConstructors().any { constructor ->
        constructor.hasAnnotation(JAVAX_INJECT) || constructor.hasAnnotation(JAKARTA_INJECT)
    }
}
