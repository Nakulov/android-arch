package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит наследников baseName, которые создаёт Dagger. Без @Inject на конструкторе их собирают руками, а
// абстрактный класс — база для других: объявлять их не нужно.
internal class InjectedClassFinder(
    private val baseName: String,
) {

    fun find(resolver: Resolver): List<KSClassDeclaration> {
        return resolver.getAllFiles()
            .flatMap { file -> findClasses(file) }
            .filter { declaration -> isInjectedChild(declaration) }
            .toList()
    }

    private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
        return container.declarations
            .filterIsInstance<KSClassDeclaration>()
            .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
    }

    private fun isInjectedChild(declaration: KSClassDeclaration): Boolean {
        return !declaration.isAbstract() && declaration.isInjected() && declaration.findSuperClass(baseName) != null
    }
}
