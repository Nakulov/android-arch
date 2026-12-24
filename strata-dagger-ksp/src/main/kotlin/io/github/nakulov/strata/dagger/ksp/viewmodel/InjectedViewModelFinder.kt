package io.github.nakulov.strata.dagger.ksp.viewmodel

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

private const val INJECT = "javax.inject.Inject"

// Находит ViewModel модуля, которые создаёт Dagger. Без @Inject на конструкторе её собирают руками, а абстрактная —
// база для других: объявлять их не нужно.
internal class InjectedViewModelFinder {

    fun find(resolver: Resolver): List<KSClassDeclaration> {
        return resolver.getAllFiles()
            .flatMap { file -> findClasses(file) }
            .filter { declaration -> isInjectedViewModel(declaration) }
            .toList()
    }

    private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
        return container.declarations
            .filterIsInstance<KSClassDeclaration>()
            .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
    }

    private fun isInjectedViewModel(declaration: KSClassDeclaration): Boolean {
        val constructors = declaration.getConstructors()
        return !declaration.isAbstract() &&
            constructors.any { constructor -> constructor.hasAnnotation(INJECT) } &&
            declaration.findSuperClass(StrataTypes.VIEW_MODEL) != null
    }
}
