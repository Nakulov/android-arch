package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class ScreenBuilderSpec : BehaviorSpec({
    val factory = makePickerScreen()

    shouldReturnTest(expected = TestRoute.Picker::class) {
        factory.routeClass
    }
    shouldReturnTest(expected = makePickerRouteSerializer()) {
        factory.routeSerializer
    }
    shouldReturnTest(expected = FullScreenPresentation) {
        factory.presentation
    }
    withGivens(
        nameFn = { case -> "тип результата с маршрута: ${case.arg1}" },
        case(arg1 = "экран", arg2 = makePickerScreen()),
        case(arg1 = "шаг контейнера", arg2 = makePickerStepScreen()),
    ) { _, resultFactory ->
        shouldReturnTest(expected = TestResult::class) {
            resultFactory.resultType
                ?.resultClass
        }
    }
    shouldReturnTest(expected = null, options = TestOptions(name = "экран без результата")) {
        makeHomeScreen().resultType
    }
    withGivens(
        nameFn = { case -> "свой переход: ${case.arg1}" },
        case(arg1 = "экран", arg2 = makeTransitionScreen(), arg3 = StrataTransitions.default),
        case(arg1 = "шаг контейнера", arg2 = makeTransitionStepScreen(), arg3 = StrataTransitions.default),
        case(arg1 = "экран с результатом", arg2 = makeTransitionPickerScreen(), arg3 = StrataTransitions.default),
        case(
            arg1 = "шаг контейнера с результатом",
            arg2 = makeTransitionPickerStepScreen(),
            arg3 = StrataTransitions.default,
        ),
        case(arg1 = "не задан", arg2 = makePickerScreen(), arg3 = null),
    ) { name, transitionFactory, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            transitionFactory.transitions
        }
    }
})
