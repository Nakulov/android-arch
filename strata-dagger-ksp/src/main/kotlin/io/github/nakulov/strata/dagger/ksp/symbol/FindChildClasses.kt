package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer

// Классы модуля, в том числе вложенные, которые наследуют baseName. Абстрактный — база для других, его здесь нет.
internal fun Resolver.findChildClasses(baseName: String): Sequence<KSClassDeclaration> {
    return getAllFiles().flatMap { file -> findClasses(file) }
        .filter { declaration -> !declaration.isAbstract() && declaration.findSuperClass(baseName) != null }
}

private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
    return container.declarations
        .filterIsInstance<KSClassDeclaration>()
        .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
}
