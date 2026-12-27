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
            arg2 = BARE_APP_CODE,
            arg3 = makeStrayScreen(),
        ),
        case(
            arg1 = "объявлен в другом модуле",
            arg2 = CONTAINER_APP_CODE,
            arg3 = makeCompiled(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileWithLibrary(library, app).outcome }
    }
})
