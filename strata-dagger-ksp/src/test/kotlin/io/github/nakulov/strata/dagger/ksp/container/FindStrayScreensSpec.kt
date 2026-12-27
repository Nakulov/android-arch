package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.app.BARE_APP_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindStrayScreensSpec : BehaviorSpec({
    // Модуль, где экран объявлен в основном стеке, а его контейнер — в FilterStack.
    val library = compileEntry(SCREEN_CODE, STRAY_LIBRARY_CODE)

    // Контейнер нужного стека может объявить другой модуль: пока приложение не собрано, это не ошибка.
    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "сам модуль собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "контейнер в стеке экрана: ${case.arg1}" },
        case(
            arg1 = "не объявлен",
            arg2 = library,
            arg3 = BARE_APP_CODE,
            arg4 = makeStrayScreen(),
        ),
        case(
            arg1 = "не объявлен, есть в двух чужих стеках",
            arg2 = library,
            arg3 = SORT_STACK_APP_CODE,
            arg4 = makeTwoStacksStrayScreen(),
        ),
        case(
            arg1 = "не объявлен, ViewModel контейнера вложена в другой класс",
            arg2 = compileEntry(SCREEN_CODE, NESTED_LIBRARY_CODE),
            arg3 = NESTED_CONTAINER_APP_CODE,
            arg4 = makeNestedStrayScreen(),
        ),
        case(
            arg1 = "объявлен в другом модуле",
            arg2 = library,
            arg3 = CONTAINER_APP_CODE,
            arg4 = makeCompiled(),
        ),
    ) { _, module, app, expected ->
        shouldReturnTest(expected) { compileWithLibrary(module, app).outcome }
    }
})
