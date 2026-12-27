package io.github.nakulov.strata.dagger.ksp.stack

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

const val NOT_STACK_CODE = """
package search

import io.github.nakulov.strata.dagger.stack.*

@StackModules
interface FilterStack
"""

const val NO_MODULES_CODE = """
package search

import io.github.nakulov.strata.dagger.stack.*

@StackModules
interface FilterStack : Stack
"""

fun makeNotStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:6: @StackModules ставится на стек: унаследуй FilterStack от Stack",
    )
}
