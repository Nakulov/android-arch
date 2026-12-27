package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Без компонента приложения: иначе добавилась бы ошибка Dagger о ненайденном модуле экрана.
const val MISSING_STACK_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*

@ScreenEntry(stack = MissingStack::class)
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

fun makeMissingStackError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:5:22 Unresolved reference 'MissingStack'.")
}
