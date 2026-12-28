package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.kotest.core.spec.style.BehaviorSpec

class ActivityEntryReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "@ActivityEntry ${case.arg1}" },
        case(
            arg1 = "не на наследнике InjectedActivity",
            arg2 = makeNotActivity(),
            arg3 = makeNotActivityError(),
        ),
        case(
            arg1 = "на абстрактной базе",
            arg2 = makeAbstractActivity(),
            arg3 = makeAbstractActivityError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
