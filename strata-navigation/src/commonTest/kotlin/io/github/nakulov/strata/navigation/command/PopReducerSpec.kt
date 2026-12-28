package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.ITEM_KEY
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
        justRun { requireDeclaredResult(TestRoute.Item(id = ITEM_KEY), picked) }
        every { requireDeclaredResult(TestRoute.Home, picked) } throws IllegalStateException(POP_UNDECLARED_MESSAGE)
    }
    val reducer = PopReducer(screens)

    withGivens(
        nameFn = { case -> "Pop: ${case.arg1}, результат: ${case.arg2}" },
        case(
            arg1 = makePopHomeStack(),
            arg2 = null,
            arg3 = makeRejected(POP_WITHOUT_TARGET_MESSAGE),
        ),
        case(
            arg1 = makePopHomePickerStack(),
            arg2 = null,
            arg3 = makeApplied(makePopHomeStack()),
        ),
        case(
            arg1 = makePopHomePickerStack(),
            arg2 = makePopPickedResult(),
            arg3 = makeApplied(makePopHomeWithResultStack()),
        ),
        case(
            arg1 = makePopHomeWithResultPickerStack(),
            arg2 = null,
            arg3 = makeApplied(makePopHomeWithResultStack()),
        ),
        case(
            arg1 = makePopHomeWithResultPickerStack(),
            arg2 = makePopPickedResult(),
            arg3 = makePopReplacedApplied(),
        ),
    ) { entries, result, expected ->
        shouldReturnTest(expected) {
            reducer.pop(makeRootTarget(entries), result)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = POP_UNDECLARED_MESSAGE) {
        reducer.pop(makeRootTarget(makePopPickerHomeStack()), makePopPickedResult())
    }
    withGivens(
        nameFn = { case -> "${case.arg1}" },
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class),
            arg2 = makeApplied(makePopHomeItemStack()),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class, isInclusive = true),
            arg2 = makeApplied(makePopHomeStack()),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Picker::class),
            arg2 = makeApplied(makePopHomeItemPickerStack()),
        ),
        case(
            arg1 = makePopToPickerWithResult(),
            arg2 = makePopDroppedApplied(),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Profile::class),
            arg2 = makeRejected(POP_TO_WITHOUT_TARGET_MESSAGE),
        ),
        case(
            arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Home::class, isInclusive = true),
            arg2 = makeRejected(POP_TO_EMPTY_STACK_MESSAGE),
        ),
    ) { command, expected ->
        shouldReturnTest(expected) {
            reducer.popTo(makeRootTarget(makePopHomeItemPickerStack()), command)
        }
    }
    withGivens(
        nameFn = { case -> "Pop со ссылкой на открывшего: ${case.arg1}" },
        case(
            arg1 = makePopHomeItemOpenedPickerStack(),
            arg2 = makeApplied(makePopHomeWithResultItemStack()),
        ),
        case(
            arg1 = makePopTabsOpenedPickerStack(),
            arg2 = makeApplied(makePopTabsWithResultStack()),
        ),
        case(
            arg1 = makePopHomeWithResultItemOpenedPickerStack(),
            arg2 = makePopOpenerReplacedApplied(),
        ),
        case(
            arg1 = makePopHomeGoneOpenerPickerStack(),
            arg2 = makePopOpenerGoneApplied(),
        ),
    ) { entries, expected ->
        shouldReturnTest(expected) {
            reducer.pop(makeRootTarget(entries), makePopPickedResult())
        }
    }
    shouldReturnTest(
        expected = makeApplied(makePopHomeWithResultItemStack()),
        options = TestOptions(name = "PopTo нескольких — получатель по нижней снятой"),
    ) {
        reducer.popTo(
            makeRootTarget(makePopHomeItemOpenedPickerSecondItemStack()),
            NavigationCommand.PopTo(
                routeClass = TestRoute.Picker::class,
                isInclusive = true,
                result = makePopPickedResult(),
            ),
        )
    }
    withGivens(
        nameFn = { case -> "Pop экрана, открытого держателем: ${case.arg1}" },
        case(
            arg1 = "хост ничего не ждёт",
            arg2 = makePopHostPickerTarget(),
            arg3 = makePopHostDeliveredApplied(),
        ),
        case(
            arg1 = "поверх незабранного",
            arg2 = makePopHostWaitingTarget(),
            arg3 = makePopHostReplacedApplied(),
        ),
    ) { name, target, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            reducer.pop(target, makePopPickedResult())
        }
    }
    withGivens(
        nameFn = { case -> "закрытие записи: ${case.arg1}" },
        case(arg1 = makePopHomePickerItemStack(), arg2 = makeApplied(makePopHomeWithResultItemStack())),
        case(arg1 = makePopHostPickerStack(), arg2 = makePopHostDeliveredApplied()),
    ) { entries, expected ->
        shouldReturnTest(expected) {
            reducer.dropEntry(
                target = makeRootTarget(entries),
                index = POP_CLOSED_INDEX,
                result = makePopPickedResult(),
            )
        }
    }
    withGivens(
        nameFn = { case -> "закрытие записи без результата: ${case.arg1}" },
        case(arg1 = makePopHomePickerItemStack(), arg2 = makeApplied(makePopHomeItemStack())),
        case(arg1 = makePopHostPickerStack(), arg2 = makeApplied(makePopHomeStack())),
    ) { entries, expected ->
        shouldReturnTest(expected) {
            reducer.dropEntry(
                target = makeRootTarget(entries),
                index = POP_CLOSED_INDEX,
                result = null,
            )
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = POP_UNDECLARED_MESSAGE,
        options = TestOptions(name = "закрытие записи с необъявленным результатом"),
    ) {
        reducer.dropEntry(
            target = makeRootTarget(makePopPickerHomeStack()),
            index = POP_CLOSED_INDEX,
            result = makePopPickedResult(),
        )
    }
})
