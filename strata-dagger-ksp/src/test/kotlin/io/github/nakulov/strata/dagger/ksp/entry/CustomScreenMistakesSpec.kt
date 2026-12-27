package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class CustomScreenMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "свой класс экрана: ${case.arg1}" },
        case(
            arg1 = "без @Inject",
            arg2 = makeManualScreen(),
            arg3 = makeManualScreenError(),
        ),
        case(
            arg1 = "с @ScreenScope",
            arg2 = makeScopedScreen(),
            arg3 = makeScopedScreenError(),
        ),
        case(
            arg1 = "с @ScreenScope на View",
            arg2 = makeScopedViewScreen(),
            arg3 = makeScopedViewScreenError(),
        ),
        case(
            arg1 = "с @StackScope",
            arg2 = makeStackScopedScreen(),
            arg3 = makeStackScopedScreenError(),
        ),
        case(
            arg1 = "с @StackScope на View, ViewModel и Router",
            arg2 = makeStackScopedPartsScreen(),
            arg3 = makeStackScopedPartsScreenErrors(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private-объявление, без @Inject и с @ScreenScope",
            arg2 = makeMistakenScreen(),
            arg3 = makeMistakenScreenErrors(),
        ),
        // Причину называет Dagger: частей экрана у класса нет.
        case(
            arg1 = "части экрана приходят не из Dagger",
            arg2 = makeNoPartsScreen(),
            arg3 = makeNoPartsScreenError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
