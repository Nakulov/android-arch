package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val HIDDEN_STACK_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*

internal interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

fun makeHiddenStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Стек FilterStack — internal в подключённом модуле: приложение его не увидит, убери internal",
    )
}
