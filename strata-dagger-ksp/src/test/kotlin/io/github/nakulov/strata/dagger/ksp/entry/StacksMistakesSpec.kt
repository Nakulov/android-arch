package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class StacksMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "класс стеков: ${case.arg1}" },
        case(
            arg1 = "без @Inject",
            arg2 = makeManualStacks(),
            arg3 = makeManualStacksError(),
        ),
        case(
            arg1 = "с @ScreenScope",
            arg2 = makeScopedStacks(),
            arg3 = makeScopedStacksError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "без @Inject вместе со своим классом контейнера",
            arg2 = makeMistakenContainer(),
            arg3 = makeMistakenContainerErrors(),
        ),
        // Своей проверки у Strata здесь нет: ошибку находит компилятор, а в следующем случае — Dagger.
        case(
            arg1 = "от другого маршрута",
            arg2 = makeOtherRouteStacks(),
            arg3 = makeOtherRouteStacksErrors(),
        ),
        case(
            arg1 = "просит то, чего нет в графе",
            arg2 = makeMissingSourceStacks(),
            arg3 = makeMissingSourceStacksError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
