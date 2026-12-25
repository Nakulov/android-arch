package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class ContainerBuilderSpec : BehaviorSpec({
    val factory = makeFlowContainer()

    shouldReturnTest(expected = TestRoute.Flow::class) {
        factory.routeClass
    }
    shouldReturnTest(expected = makeFlowRouteSerializer()) {
        factory.routeSerializer
    }
    shouldReturnTest(expected = FullScreenPresentation) {
        factory.presentation
    }
    shouldReturnTest(expected = TestResult::class) {
        factory.resultType
            ?.resultClass
    }
    shouldReturnTest(expected = null, options = TestOptions(name = "контейнер без результата")) {
        makeSlotContainer().resultType
    }
    withGivens(
        nameFn = { case -> "свой переход: ${case.arg1}" },
        case(arg1 = "контейнер", arg2 = makeTransitionContainer(), arg3 = StrataTransitions.default),
        case(
            arg1 = "контейнер с результатом",
            arg2 = makeTransitionFlowContainer(),
            arg3 = StrataTransitions.default,
        ),
        case(
            arg1 = "контейнер с одним стеком",
            arg2 = makeTransitionSingleContainer(),
            arg3 = StrataTransitions.default,
        ),
        case(
            arg1 = "контейнер с одним стеком и результатом",
            arg2 = makeTransitionSingleFlowContainer(),
            arg3 = StrataTransitions.default,
        ),
        case(arg1 = "не задан", arg2 = makeFlowContainer(), arg3 = null),
    ) { name, transitionFactory, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            transitionFactory.transitions
        }
    }
    withGivens(
        nameFn = { case -> "«назад» с первого экрана не первого стека: ${case.arg1}" },
        case(arg1 = "не задан", arg2 = makeTransitionContainer(), arg3 = StackBack.ToStart),
        case(
            arg1 = "контейнер с результатом, не задан",
            arg2 = makeTransitionFlowContainer(),
            arg3 = StackBack.ToStart,
        ),
        case(arg1 = "контейнер", arg2 = makeCloseContainer(), arg3 = StackBack.Close),
        case(arg1 = "контейнер с результатом", arg2 = makeCloseFlowContainer(), arg3 = StackBack.Close),
    ) { name, stackBackFactory, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            stackBackFactory.stackBack
        }
    }
    shouldReturnTest(expected = makeFlowStacks()) {
        factory.findStacks(makeFlowRoute())
    }
    withGivens(
        nameFn = { case -> "неверные стеки: ${case.arg1}" },
        case(arg1 = "пустые", arg2 = makeEmptyStacksContainer()),
        case(arg1 = "с повтором", arg2 = makeRepeatedStacksContainer()),
    ) { _, invalidFactory ->
        shouldThrowWithMessageTest<IllegalArgumentException>(message = INVALID_STACKS_MESSAGE) {
            invalidFactory.findStacks(TestRoute.Tabs)
        }
    }
    given(name = "контейнер получает область от хоста и рисует её слот") {
        val shownSlots = mutableSetOf<String>()
        val scope = makeSlotScope(shownSlots)
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalContainerScope provides scope) {
                        makeSlotContainer().Content(TestRoute.Tabs)
                    }
                }
                waitForIdle()
            }
            then {
                shownSlots shouldBe makeShownSlots()
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NO_CONTAINER_SCOPE_MESSAGE) {
        runComposeUiTest {
            setContent { makeSlotContainer().Content(TestRoute.Tabs) }
            waitForIdle()
        }
    }
})
