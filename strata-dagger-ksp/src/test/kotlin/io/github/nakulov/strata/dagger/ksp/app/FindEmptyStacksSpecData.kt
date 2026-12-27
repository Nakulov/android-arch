package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val COMPONENT_PLACE = "Source1.kt:11"

// Без StrataAppModule в modules, как BARE_APP_CODE: иначе добавилась бы ошибка Dagger о ненайденном модуле.
fun makeEmptyStackApp(request: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.stack.*

        interface EmptyStack : Stack

        @StrataApp
        @Component
        interface AppComponent {
            $request
        }

        typealias EmptyStackFactory = StackFactory<EmptyStack>
    """
}

fun makeEmptyStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$COMPONENT_PLACE: В EmptyStack нет экранов: добавь @ScreenEntry(stack = EmptyStack::class) или подключи " +
            "модуль с ними",
        "$COMPONENT_PLACE: [Dagger/MissingBinding] io.github.nakulov.strata.dagger.stack.StackFactory" +
            "<app.EmptyStack> cannot be provided without an @Inject constructor or an @Provides-annotated method.",
    )
}
