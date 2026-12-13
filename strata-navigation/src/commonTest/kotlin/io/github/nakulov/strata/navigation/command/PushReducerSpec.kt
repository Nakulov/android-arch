package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class PushReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val homeEntry = makePushHomeEntry()
    val pickerEntry = makePushPickerEntry()
    val secondItemEntry = makePushSecondItemEntry()
    val entryFactory = mockk<EntryFactory> {
        every { createEntry(TestRoute.Home) } returns homeEntry
        every { createEntry(TestRoute.Picker) } returns pickerEntry
        every { createEntry(makePushItemRoute()) } returns secondItemEntry
    }
    val reducer = PushReducer(entryFactory)

    withGivens(
        nameFn = { case -> "${case.arg1}" },
        case(
            arg1 = NavigationCommand.Push(route = TestRoute.Picker),
            arg2 = makeHomeItemStack(),
            arg3 = makeHomeItemPickerStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute()),
            arg2 = makeHomeItemStack(),
            arg3 = makeHomeItemSecondItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
            arg2 = makeHomeItemPickerStack(),
            arg3 = makeHomeItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.MoveToTop),
            arg2 = makeHomeItemPickerStack(),
            arg3 = makeHomePickerItemStack(),
        ),
    ) { command, entries, expected ->
        shouldReturnTest(expected = makePushApplied(expected)) {
            reducer.push(makePushTarget(entries), command)
        }
    }
    shouldReturnTest(expected = makePushApplied(makeHomePickerStack())) {
        reducer.replace(makePushTarget(makeHomeItemStack()), NavigationCommand.Replace(route = TestRoute.Picker))
    }
    shouldReturnTest(expected = makePushApplied(makeHomePickerStack())) {
        reducer.newStack(makePushTarget(makeHomeItemStack()), makeHomePickerNewStack())
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_NEW_STACK_MESSAGE) {
        reducer.newStack(makePushTarget(makeHomeItemStack()), makeEmptyNewStack())
    }
})
