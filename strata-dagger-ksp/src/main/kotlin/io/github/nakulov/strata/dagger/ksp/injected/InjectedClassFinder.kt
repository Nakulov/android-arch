package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import io.github.nakulov.strata.dagger.ksp.symbol.findChildClasses
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит наследников baseName, которые создаёт Dagger. Без @Inject на конструкторе их собирают руками: объявлять их не
// нужно.
internal class InjectedClassFinder(
    private val baseName: String,
) {

    fun find(resolver: Resolver): List<KSClassDeclaration> {
        return resolver.findChildClasses(baseName)
            .filter { declaration -> declaration.isInjected() }
            .toList()
    }
}
