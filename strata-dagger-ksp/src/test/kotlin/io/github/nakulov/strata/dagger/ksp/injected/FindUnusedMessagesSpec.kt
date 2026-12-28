package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindUnusedMessagesSpec : BehaviorSpec({
    // Модуль с ViewModel и своим классом экрана без объявлений: один на все случаи, приложение его не меняет.
    val library = compileEntry(SCREEN_CODE, makeUndeclaredLibrary())

    // Объявить экран может другой модуль, поэтому сам модуль собирается молча.
    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль без объявлений")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "классы подключённого модуля: ${case.arg1}" },
        // Об экране сообщение одно: о его ViewModel второго нет.
        case(
            arg1 = "никто не использует",
            arg2 = makeApp(),
            arg3 = makeUnusedLibraryWarnings(),
        ),
        case(
            arg1 = "объявило приложение",
            arg2 = makeDeclaringApp(),
            arg3 = makeCompiled(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileWithLibrary(library, app).outcome }
    }

    withGivens(
        nameFn = { case -> "классы самого приложения: ${case.arg1}" },
        case(
            arg1 = "ViewModel никто не использует",
            arg2 = makeApp(code = ITEM_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel с jakarta.inject.Inject никто не использует",
            arg2 = makeApp(code = JAKARTA_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel внутри объекта никто не использует",
            arg2 = makeApp(code = "object Item { $ITEM_VIEW_MODEL }"),
            arg3 = makeItemWarning(),
        ),
        // Такая ViewModel найдена только на втором проходе, когда граф приложения уже собран.
        case(
            arg1 = "базовый класс ViewModel создаёт другой процессор",
            arg2 = makeApp(code = GENERATED_BASE_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel без @Inject",
            arg2 = makeApp(code = MANUAL_VIEW_MODEL),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "базовый класс экрана — abstract",
            arg2 = makeApp(code = ABSTRACT_SCREEN),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "контейнер никто не использует",
            arg2 = makeApp(code = CONTAINER),
            arg3 = makeContainerWarning(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, app).outcome }
    }
})
