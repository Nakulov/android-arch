package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

// Модули для списка в аннотации Dagger. Разделители каждый список задаёт сам: в одну строку или по модулю на строку.
internal fun createModuleReferences(modules: List<ClassName>): List<CodeBlock> {
    return modules.map { module -> CodeBlock.of(format = "%T::class", module) }
}
