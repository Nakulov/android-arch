package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class EntryFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val startRoutes = makeFactoryTabs()
    val ids = makeFactoryIds()
    val screens = mockk<Screens> {
        every { findStacks(TestRoute.Home) } returns null
        every { findStacks(TestRoute.Feed) } returns null
        every { findStacks(TestRoute.Profile) } returns null
        every { findStacks(TestRoute.Tabs) } returns startRoutes
    }
    val idSupplier = mockk<() -> String> {
        every { this@mockk() } returnsMany ids
    }
    val factory = EntryFactory(screens, idSupplier)

    withGivens(
        nameFn = { case -> "запись маршрута: ${case.arg1}" },
        case(arg1 = TestRoute.Home, arg2 = makeFactoryHomeEntry()),
        case(arg1 = TestRoute.Tabs, arg2 = makeFactoryTabsEntry()),
    ) { route, expected ->
        shouldReturnTest(expected) {
            factory.createEntry(route)
        }
    }
})
