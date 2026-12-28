package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.joinToCode

internal fun createMapCode(entries: List<CodeBlock>): CodeBlock {
    return if (entries.isEmpty()) {
        CodeBlock.of(format = "emptyMap()")
    } else {
        entries.joinToCode(
            separator = ",\n",
            prefix = "mapOf(\n⇥",
            suffix = ",\n⇤)",
        )
    }
}
