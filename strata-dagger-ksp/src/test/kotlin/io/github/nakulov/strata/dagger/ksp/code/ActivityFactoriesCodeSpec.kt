package io.github.nakulov.strata.dagger.ksp.code

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroidWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityFactoriesCodeSpec : BehaviorSpec({
    // Модуль с internal Activity в своём стеке: приложение видит только её модуль Dagger.
    val library = compileAndroid(SCREEN_CODE, makeActivityLibrary())

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль с Activity собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "приложение на Android: ${case.arg1}" },
        // ViewModel своей Activity лежит в подключённом модуле: приложение не считает её забытой.
        case(
            arg1 = "Activity в подключённом модуле и в самом приложении",
            arg2 = compileAndroidWithLibrary(library, makeActivitiesApp()),
            arg3 = ACTIVITIES_MODULE_CODE,
        ),
        case(
            arg1 = "Activity внутри объекта",
            arg2 = compileAndroid(SCREEN_CODE, makeNestedActivityApp()),
            arg3 = NESTED_ACTIVITY_MODULE_CODE,
        ),
        case(
            arg1 = "без Activity",
            arg2 = compileAndroid(SCREEN_CODE, makeNoActivitiesApp()),
            arg3 = NO_ACTIVITIES_MODULE_CODE,
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }
})
