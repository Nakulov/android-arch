package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ForgottenViewModelsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "ViewModel модуля: ${case.arg1}" },
        case(
            arg1 = "без объявления",
            arg2 = makeForgotten(),
            arg3 = makeForgottenError(),
        ),
        case(
            arg1 = "с jakarta.inject.Inject без объявления",
            arg2 = makeJakartaForgotten(),
            arg3 = makeForgottenError(),
        ),
        case(
            arg1 = "open без объявления",
            arg2 = makeOpenForgotten(),
            arg3 = makeOpenForgottenError(),
        ),
        case(
            arg1 = "наследник базовой без объявления",
            arg2 = makeForgottenChild(),
            arg3 = makeForgottenChildError(),
        ),
        case(
            arg1 = "внутри объекта, без объявления",
            arg2 = makeNestedForgotten(),
            arg3 = makeNestedForgottenError(),
        ),
        case(
            arg1 = "две без объявления",
            arg2 = makeTwoForgotten(),
            arg3 = makeTwoForgottenErrors(),
        ),
        case(
            arg1 = "без @Inject",
            arg2 = makeManual(),
            arg3 = makeCompiled(),
        ),
        // О @Inject на абстрактном классе сообщает сам Dagger.
        case(
            arg1 = "abstract с @Inject",
            arg2 = makeAbstractInjected(),
            arg3 = makeAbstractInjectedError(),
        ),
        // Одна причина — одно сообщение.
        case(
            arg1 = "в объявлении с ошибкой",
            arg2 = makeRejectedEntry(),
            arg3 = makeRejectedEntryError(),
        ),
        // Ошибка объявления не прячет забытую ViewModel другого экрана.
        case(
            arg1 = "без объявления, рядом private",
            arg2 = makeRejectedNearby(),
            arg3 = makeRejectedNearbyError(),
        ),
        case(
            arg1 = "без объявления, а в соседнем объявлении тип не найден",
            arg2 = makeUnresolvedNearby(),
            arg3 = makeUnresolvedNearbyError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    // ItemViewModel найдена только на втором проходе: её базовый класс создаёт другой процессор.
    shouldReturnTest(expected = VIEW_MODELS_CODE, options = TestOptions(name = "сводный файл называет все ViewModel")) {
        compileEntry(SCREEN_CODE, makeLateViewModel()).files["StrataViewModels.kt"]
    }
})
