package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.OutsidePresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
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
    val insideFactory = mockk<ScreenFactory<*>> {
        every { presentation } returns FullScreenPresentation
    }
    val outsideFactory = mockk<ScreenFactory<*>> {
        every { presentation } returns OutsidePresentation()
    }
    // Profile в спеке — чужая Activity.
    val screens = mockk<Screens> {
        every { requireFactory(TestRoute.Home) } returns insideFactory
        every { requireFactory(TestRoute.Picker) } returns insideFactory
        every { requireFactory(makePushItemRoute()) } returns insideFactory
        every { requireFactory(TestRoute.Profile) } returns outsideFactory
    }
    val reducer = PushReducer(entryFactory, screens)

    withGivens(
        nameFn = { case -> "${case.arg1}" },
        case(
            arg1 = NavigationCommand.Push(route = TestRoute.Picker),
            arg2 = makePushHomeItemStack(),
            arg3 = makePushHomeItemPickerStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute()),
            arg2 = makePushHomeItemStack(),
            arg3 = makePushHomeItemSecondItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = makePushHomeItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.MoveToTop),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = makePushHomePickerItemStack(),
        ),
    ) { command, entries, expected ->
        shouldReturnTest(expected = makeApplied(expected)) {
            reducer.push(makeRootTarget(entries), command)
        }
    }
    withGivens(
        nameFn = { case -> "pushAbove ${case.arg1}, граница ${case.arg3}" },
        case(
            arg1 = NavigationCommand.Push(route = TestRoute.Picker),
            arg2 = makePushHomeItemStack(),
            arg3 = PUSH_BOUNDARY_HOME,
            arg4 = makePushHomeItemOpenedPickerStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = PUSH_BOUNDARY_HOME,
            arg4 = makePushHomeOpenedItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = PUSH_BOUNDARY_ITEM,
            arg4 = makePushHomeItemPickerOpenedSecondItemStack(),
        ),
        case(
            arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.MoveToTop),
            arg2 = makePushHomeItemPickerStack(),
            arg3 = PUSH_BOUNDARY_HOME,
            arg4 = makePushHomePickerOpenedItemStack(),
        ),
    ) { command, entries, boundaryIndex, expected ->
        shouldReturnTest(expected = makeApplied(expected)) {
            reducer.pushAbove(
                target = makeRootTarget(entries),
                command = command,
                boundaryIndex = boundaryIndex,
                openerId = HOME_ID,
            )
        }
    }
    shouldReturnTest(expected = makeApplied(makePushHomePickerStack())) {
        reducer.replace(makeRootTarget(makePushHomeItemStack()), NavigationCommand.Replace(route = TestRoute.Picker))
    }
    shouldReturnTest(
        expected = makeApplied(makePushHomeOpenedSecondItemStack()),
        options = TestOptions(name = "Replace записи со ссылкой — ссылка у новой"),
    ) {
        reducer.replace(
            makeRootTarget(makePushHomeOpenedPickerStack()),
            NavigationCommand.Replace(route = makePushItemRoute()),
        )
    }
    shouldReturnTest(expected = makeApplied(makePushHomePickerStack())) {
        reducer.newStack(makeRootTarget(makePushHomeItemStack()), makePushHomePickerNewStack())
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_NEW_STACK_MESSAGE) {
        reducer.newStack(makeRootTarget(makePushHomeItemStack()), makePushEmptyNewStack())
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = OUTSIDE_REPLACED_MESSAGE) {
        reducer.replace(makeRootTarget(makePushHomeItemStack()), NavigationCommand.Replace(route = TestRoute.Profile))
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = OUTSIDE_NEW_STACK_MESSAGE) {
        reducer.newStack(makeRootTarget(makePushHomeItemStack()), makePushOutsideNewStack())
    }
})
