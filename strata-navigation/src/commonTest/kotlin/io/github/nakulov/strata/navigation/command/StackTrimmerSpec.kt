package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.kotest.core.spec.style.BehaviorSpec

class StackTrimmerSpec : BehaviorSpec({
    val trimmer = StackTrimmer()

    withGivens(
        nameFn = { case -> "над источником: ${case.arg1}" },
        case(
            arg1 = makeTrimItemPush(IfExists.Add),
            arg2 = makePushHomeItemStack(),
            arg3 = makeTrimHomeStack(),
        ),
        case(
            arg1 = makeTrimItemPush(IfExists.PopTo),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = makePushHomeItemStack(),
        ),
        case(
            arg1 = makeTrimItemPush(IfExists.MoveToTop),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = makePushHomeItemStack(),
        ),
        case(
            arg1 = makeTrimItemPush(IfExists.PopTo),
            arg2 = makePushHomePickerStack(),
            arg3 = makeTrimHomeStack(),
        ),
        case(
            arg1 = makeTrimItemPush(IfExists.PopTo),
            arg2 = makePushHomeItemSecondItemStack(),
            arg3 = makeTrimHomeSecondItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Sequence(commands = listOf(makeTrimItemPush(IfExists.PopTo))),
            arg2 = makePushHomeItemStack(),
            arg3 = makeTrimHomeStack(),
        ),
        case(
            arg1 = NavigationCommand.OnRoot(command = makeTrimItemPush(IfExists.PopTo)),
            arg2 = makePushHomeItemStack(),
            arg3 = makeTrimHomeStack(),
        ),
        case(
            arg1 = NavigationCommand.Pop(),
            arg2 = makeTrimHomeStack(),
            arg3 = makeTrimHomeStack(),
        ),
    ) { command, entries, expected ->
        shouldReturnTest(expected = makeRootTarget(expected)) {
            trimmer.trimAbove(
                makeRootTarget(entries),
                HOME_ID,
                command,
            )
        }
    }
    shouldReturnTest(
        expected = makeRootTarget(makePushHomeItemStack()),
        options = TestOptions(name = "записи под источником остаются"),
    ) {
        trimmer.trimAbove(
            makeRootTarget(makePushHomeItemPickerStack()),
            ITEM_ID,
            NavigationCommand.Pop(),
        )
    }
})
