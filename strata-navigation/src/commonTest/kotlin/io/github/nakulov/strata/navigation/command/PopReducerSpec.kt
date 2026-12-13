package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk

class PopReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val picked = makePopPickedResult()
    val screens = mockk<Screens> {
        justRun { requireDeclaredResult(TestRoute.Picker, picked) }
        every { requireDeclaredResult(TestRoute.Home, picked) } throws IllegalStateException(POP_UNDECLARED_MESSAGE)
    }
    val reducer = PopReducer(screens)

    shouldReturnTest(expected = makePopRejected(POP_WITHOUT_TARGET_MESSAGE)) {
        reducer.pop(makePopTarget(makePopHomeStack()), result = null)
    }
    withGivens(
        nameFn = { case -> "Pop с результатом: ${case.arg1}" },
        case(arg1 = null, arg2 = makePopApplied(makePopHomeStack())),
        case(arg1 = makePopPickedResult(), arg2 = makePopApplied(makePopHomeWithResultStack())),
    ) { result, expected ->
        shouldReturnTest(expected) {
            reducer.pop(makePopTarget(makePopHomePickerStack()), result)
        }
    }
    withGivens(
        nameFn = { case -> "Pop над незабранным результатом: ${case.arg1}" },
        case(arg1 = null, arg2 = makePopApplied(makePopHomeWithResultStack())),
        case(arg1 = makePopPickedResult(), arg2 = makePopReplacedApplied()),
    ) { result, expected ->
        shouldReturnTest(expected) {
            reducer.pop(makePopTarget(makePopHomeWithResultPickerStack()), result)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = POP_UNDECLARED_MESSAGE) {
        reducer.pop(makePopTarget(makePopPickerHomeStack()), makePopPickedResult())
    }
    withGivens(
        nameFn = { case -> "${case.arg1}" },
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class),
            arg2 = makePopApplied(makePopHomeItemStack()),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class, isInclusive = true),
            arg2 = makePopApplied(makePopHomeStack()),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Picker::class),
            arg2 = makePopApplied(makePopHomeItemPickerStack()),
        ),
        case(
            arg1 = makePopToPickerWithResult(),
            arg2 = makePopDroppedApplied(),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Profile::class),
            arg2 = makePopRejected(POP_TO_WITHOUT_TARGET_MESSAGE),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Home::class, isInclusive = true),
            arg2 = makePopRejected(POP_TO_EMPTY_STACK_MESSAGE),
        ),
    ) { command, expected ->
        shouldReturnTest(expected) {
            reducer.popTo(makePopTarget(makePopHomeItemPickerStack()), command)
        }
    }
})
