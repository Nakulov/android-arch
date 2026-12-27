package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.isInternal
import com.google.devtools.ksp.processing.Resolver
import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.AppStack

// internal-стеки подключённых модулей: созданный код называет стек по имени, а приложение его не видит. У стека из
// самого приложения есть исходный файл: такому стеку internal не мешает.
internal fun findHiddenStacks(resolver: Resolver, stacks: List<AppStack>): List<ClassName> {
    return stacks.map { stack -> stack.stack }
        .filter { stack ->
            val declaration = requireNotNull(resolver.getClassDeclarationByName(stack.canonicalName))
            declaration.isInternal() && declaration.containingFile == null
        }
}
