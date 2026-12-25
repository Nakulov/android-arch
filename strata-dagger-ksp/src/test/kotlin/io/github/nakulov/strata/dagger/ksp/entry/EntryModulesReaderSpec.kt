package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class EntryModulesReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "модули экрана: ${case.arg1}" },
        case(
            arg1 = "два internal, зависимости получают View и Router",
            arg2 = makeTwoModulesEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "у экрана со своим классом",
            arg2 = makeCustomScreenModulesEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "через typealias",
            arg2 = makeAliasModuleEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "модуль создаёт другой процессор",
            arg2 = makeGeneratedModuleEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "второй экран не видит модуль первого",
            arg2 = makeForeignModuleEntry(),
            arg3 = makeForeignModuleError(),
        ),
        case(
            arg1 = "модуля не существует",
            arg2 = makeMissingModuleEntry(),
            arg3 = makeMissingModuleError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
