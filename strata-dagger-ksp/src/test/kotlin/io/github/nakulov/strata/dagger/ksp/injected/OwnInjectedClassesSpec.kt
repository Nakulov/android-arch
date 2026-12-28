package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class OwnInjectedClassesSpec : BehaviorSpec({
    val compiled = compileEntry(SCREEN_CODE, makeDeclaredScreen())

    withGivens(
        nameFn = { case -> "указатель: ${case.arg1}" },
        case(
            arg1 = "ViewModel",
            arg2 = "search_SearchViewModel.kt",
            arg3 = VIEW_MODEL_INDEX_CODE,
        ),
        case(
            arg1 = "свой класс экрана",
            arg2 = "search_SearchScreen.kt",
            arg3 = SCREEN_INDEX_CODE,
        ),
        // Такая ViewModel найдена только на втором проходе.
        case(
            arg1 = "ViewModel, чей базовый класс создаёт другой процессор",
            arg2 = "search_ItemViewModel.kt",
            arg3 = LATE_VIEW_MODEL_INDEX_CODE,
        ),
    ) { _, fileName, expected ->
        shouldReturnTest(expected) { compiled.files[fileName] }
    }
})
