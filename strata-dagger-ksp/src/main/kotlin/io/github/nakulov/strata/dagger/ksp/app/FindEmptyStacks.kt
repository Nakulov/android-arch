package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName

// Стеки, фабрику которых просит компонент приложения, а экранов в них нет. known — стеки с экранами и основной.
internal fun findEmptyStacks(app: KSClassDeclaration, known: Set<ClassName>): List<ClassName> {
    val functionTypes = app.getAllFunctions()
        .mapNotNull { function -> function.returnType }
    val propertyTypes = app.getAllProperties()
        .map { property -> property.type }
    return (functionTypes + propertyTypes).map { reference -> reference.resolve() }
        .map { type -> type.expandAlias() }
        .filter { type -> type.getQualifiedName() == StrataTypes.STACK_FACTORY }
        .mapNotNull { type -> findStack(type) }
        .filterNot { stack -> stack in known }
        .distinct()
        .toList()
}

private fun findStack(factory: KSType): ClassName? {
    val argument = factory.arguments
        .single()
    val stack = argument.type
        ?.resolve()
        ?.expandAlias()
    val declaration = stack?.declaration as? KSClassDeclaration
    return declaration?.toClassName()
}
