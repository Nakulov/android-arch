package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ForgottenScreensSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "класс экрана: ${case.arg1}" },
        // Ошибка одна: о ViewModel этого экрана второго сообщения нет.
        case(
            arg1 = "без объявления",
            arg2 = makeForgottenScreen(),
            arg3 = makeForgottenScreenError(),
        ),
        case(
            arg1 = "без объявления, а его View и ViewModel объявлены без класса",
            arg2 = makeUnusedScreen(),
            arg3 = makeUnusedScreenError(),
        ),
        case(
            arg1 = "без объявления и без @Inject",
            arg2 = makeManualScreen(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "abstract без объявления",
            arg2 = makeBaseScreen(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "open с параметром типа, без объявления",
            arg2 = makeOpenBaseScreen(),
            arg3 = makeUnusedScreenError(),
        ),
        // Одна причина — одно сообщение.
        case(
            arg1 = "в объявлении с ошибкой",
            arg2 = makeRejectedScreen(),
            arg3 = makeRejectedScreenError(),
        ),
        // О ненайденной ViewModel сообщает сам Dagger.
        case(
            arg1 = "без объявления, ViewModel не найдена",
            arg2 = makeUnresolvedScreen(),
            arg3 = makeUnresolvedScreenError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    shouldReturnTest(expected = SCREENS_CODE, options = TestOptions(name = "сводный файл называет класс экрана")) {
        compileEntry(SCREEN_CODE, makeDeclaredScreen()).files["StrataScreens.kt"]
    }
})
