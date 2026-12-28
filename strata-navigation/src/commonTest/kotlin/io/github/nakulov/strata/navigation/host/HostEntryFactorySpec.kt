package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.get
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshot
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshotKey
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeHomeEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makeProfileEntry
import io.github.nakulov.strata.navigation.makeTreeState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class HostEntryFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator>()
    val receiver = mockk<NavigationResultReceiver>()
    val closeConsumer = mockk<(NavigationResult?) -> Unit>()
    val holder = mockk<NavigationHolder> {
        every { screens } returns makeEntryFactoryScreens()
        every { createNavigator(ENTRY_FACTORY_ID) } returns navigator
        every { createResultReceiver(ENTRY_FACTORY_ID) } returns receiver
        every { createEntryCloseConsumer(ENTRY_FACTORY_ID) } returns closeConsumer
    }
    val entryFactory = HostEntryFactory(holder, ContainerOwners())

    shouldReturnTest(
        expected = navigator,
        options = TestOptions(name = "Navigator записи — в её метаданных"),
    ) {
        entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
            .metadata[NavigatorKey]
    }

    shouldReturnTest(
        expected = ENTRY_FACTORY_PRESENTATION_VALUE,
        options = TestOptions(name = "метаданные Presentation остаются"),
    ) {
        entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
            .metadata[ENTRY_FACTORY_PRESENTATION_KEY]
    }

    shouldReturnTest<Any?>(
        expected = EntrySnapshot(state = makeEntryFactoryState(), entryId = ENTRY_FACTORY_ID),
        options = TestOptions(name = "снимок записи и дерева — в её метаданных"),
    ) {
        entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
            .metadata[EntrySnapshotKey]
    }

    withGivens(
        nameFn = { case -> "стек записи в её метаданных: ${case.arg1.id}" },
        case(arg1 = makeHomeEntry(), arg2 = StackAddress.Root),
        case(
            arg1 = makeFeedEntry(),
            arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
        ),
        case(
            arg1 = makeItemEntry(),
            arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
        ),
        case(
            arg1 = makeProfileEntry(),
            arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
        ),
    ) { entry, expected ->
        every { holder.createNavigator(entry.id) } returns navigator
        every { holder.createResultReceiver(entry.id) } returns receiver
        every { holder.createEntryCloseConsumer(entry.id) } returns closeConsumer
        shouldReturnTest<Any?>(expected) {
            entryFactory.createNavEntry(entry, makeTreeState())
                .metadata[StackKey]
        }
    }
})
