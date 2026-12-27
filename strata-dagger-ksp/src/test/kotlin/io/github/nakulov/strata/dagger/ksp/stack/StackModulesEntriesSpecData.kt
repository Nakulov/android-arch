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

const val STACK_MODULES_CODE = """package search

import dagger.Module

@Module(includes = [TitleModule::class])
public object FilterStackModules
"""

fun makeNotStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:6: @StackModules ставится на стек: унаследуй FilterStack от Stack",
    )
}
