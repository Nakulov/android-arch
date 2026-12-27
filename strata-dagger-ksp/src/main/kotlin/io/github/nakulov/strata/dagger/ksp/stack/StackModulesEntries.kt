package io.github.nakulov.strata.dagger.ksp.stack

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createStackModulesFile
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses

// Стеки самого модуля с @StackModules: для каждого создаёт модуль Dagger, который подключит приложение.
internal class StackModulesEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    // Стеки последнего прохода, модуль которых ещё не найден: KSP покажет их на следующем.
    val unresolved: List<KSClassDeclaration>
        get() = unresolvedStacks

    private var unresolvedStacks = emptyList<KSClassDeclaration>()

    // Создаёт код стеков этого прохода.
    fun processNew(resolver: Resolver) {
        val (stacks, others) = resolver.getSymbolsWithAnnotation(StrataTypes.STACK_MODULES)
            .filterIsInstance<KSClassDeclaration>()
            .partition { declaration -> declaration.findSuperClass(StrataTypes.STACK) != null }
        others.forEach { declaration -> logger.error(createNotStackMessage(declaration), declaration) }
        val modulesByStack = stacks.associateWith { stack -> readModules(stack) }
        modulesByStack.forEach { (stack, modules) ->
            modules?.let { found -> generate(stack, found) }
        }
        unresolvedStacks = stacks.filter { stack -> modulesByStack[stack] == null }
    }

    // null — один из модулей ещё не найден.
    private fun readModules(stack: KSClassDeclaration): List<ClassName>? {
        val annotation = requireNotNull(stack.findAnnotation(StrataTypes.STACK_MODULES))
        return annotation.readClasses(name = "modules")
    }

    private fun generate(stack: KSClassDeclaration, modules: List<ClassName>) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(stack.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        createStackModulesFile(stack.toClassName(), modules).writeTo(codeGenerator, dependencies)
    }

    private fun createNotStackMessage(declaration: KSClassDeclaration): String {
        val name = declaration.simpleName
        return "@StackModules ставится на стек: унаследуй ${name.asString()} от Stack"
    }
}
