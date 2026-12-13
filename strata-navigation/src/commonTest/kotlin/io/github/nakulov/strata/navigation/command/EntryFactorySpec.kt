package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class EntryFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val tabs = makeFactoryTabs()
    val ids = makeFactoryIds()
    val screens = mockk<Screens> {
        every { findTabs(TestRoute.Home) } returns null
        every { findTabs(TestRoute.Feed) } returns null
        every { findTabs(TestRoute.Profile) } returns null
        every { findTabs(TestRoute.Tabs) } returns tabs
    }
    val idSupplier = mockk<() -> String>()
    every { idSupplier() } returnsMany ids
    val factory = EntryFactory(screens, idSupplier)

    shouldReturnTest(expected = makeFactoryHomeEntry()) {
        factory.createEntry(TestRoute.Home)
    }
    shouldReturnTest(expected = makeFactoryTabsEntry()) {
        factory.createEntry(TestRoute.Tabs)
    }
})
