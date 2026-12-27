package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

// Без StrataAppModule в modules, как BARE_APP_CODE: иначе добавилась бы ошибка Dagger о ненайденном модуле.
const val EMPTY_STACK_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.*

interface EmptyStack : Stack

@StrataApp
@Component
interface AppComponent {
    fun getEmptyStack(): StackFactory<EmptyStack>
}
"""

fun makeEmptyStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: В EmptyStack нет экранов: добавь @ScreenEntry(stack = EmptyStack::class) или подключи " +
            "модуль с ними",
        "Source1.kt:11: [Dagger/MissingBinding] io.github.nakulov.strata.dagger.stack.StackFactory<app.EmptyStack> " +
            "cannot be provided without an @Inject constructor or an @Provides-annotated method.",
    )
}
