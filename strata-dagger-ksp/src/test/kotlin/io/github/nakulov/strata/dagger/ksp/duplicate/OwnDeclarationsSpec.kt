package io.github.nakulov.strata.dagger.ksp.duplicate

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class OwnDeclarationsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "объявления модуля: ${case.arg1}" },
        case(
            arg1 = "маршрут объявлен дважды",
            arg2 = makeTwiceEntries(),
            arg3 = makeTwiceError(),
        ),
        case(
            arg1 = "маршрут объявлен трижды",
            arg2 = makeThriceEntries(),
            arg3 = makeThriceError(),
        ),
        // Все повторы сразу: иначе их пришлось бы исправлять по одному за сборку.
        case(
            arg1 = "два маршрута объявлены дважды",
            arg2 = makeTwoRepeatsEntries(),
            arg3 = makeTwoRepeatsError(),
        ),
        case(
            arg1 = "тип второго объявления создаёт другой процессор",
            arg2 = makeLateEntries(),
            arg3 = makeLateError(),
        ),
        // Ошибка одного объявления не прячет повтор маршрута у других.
        case(
            arg1 = "маршрут объявлен дважды, рядом private",
            arg2 = makePrivateNearbyEntries(),
            arg3 = makePrivateNearbyError(),
        ),
        case(
            arg1 = "маршруты с одним именем, один вложенный",
            arg2 = makeSameNameEntries(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "маршрут internal",
            arg2 = makeInternalRouteEntry(),
            arg3 = makeCompiled(),
        ),
        // Ошибка — на функции с аннотацией, а не на её перегрузке с параметром.
        case(
            arg1 = "контракт объявлен дважды",
            arg2 = makeTwiceContract(),
            arg3 = makeTwiceContractError(),
        ),
        case(
            arg1 = "контракт объявлен дважды, параметр типа — через typealias",
            arg2 = makeAliasArgumentContracts(),
            arg3 = makeAliasArgumentError(),
        ),
        case(
            arg1 = "контракты с разным параметром типа",
            arg2 = makeOtherArgumentContracts(),
            arg3 = makeCompiled(),
        ),
    ) { _, entries, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entries).outcome }
    }
})
