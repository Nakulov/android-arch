package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.get
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
import io.github.nakulov.strata.navigation.holder.Navigator
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class HostEntryFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator>()
    val receiver = mockk<NavigationResultReceiver>()
    val holder = mockk<NavigationHolder> {
        every { screens } returns makeEntryFactoryScreens()
        every { createNavigator(ENTRY_FACTORY_ID) } returns navigator
        every { createResultReceiver(ENTRY_FACTORY_ID) } returns receiver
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
})
