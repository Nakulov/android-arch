package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

private const val FIRST_ROUTER = "Router до поворота"
private const val SECOND_ROUTER = "Router после поворота"
private const val FIRST_VIEW = "View до поворота"
private const val SECOND_VIEW = "View после поворота"

@OptIn(StrataDaggerGeneratedApi::class)
class RetainedActivitySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val holder = mockk<NavigationHolder>()
    val closer = mockk<ActivityCloser>()
    val logger = mockk<StrataScreenLogger>()
    val stack = mockk<StackSlot>()
    val routerFactory = mockk<ActivityRouterFactory<String>> {
        every {
            create(
                holder,
                closer,
                logger,
            )
        } returnsMany listOf(FIRST_ROUTER, SECOND_ROUTER)
    }
    val viewFactory = mockk<ActivityViewFactory<String>> {
        every { create(stack) } returnsMany listOf(FIRST_VIEW, SECOND_VIEW)
    }
    val component = mockk<ActivityComponent<String, String, String, String>> {
        every { getRouterFactory() } returns routerFactory
        every { getViewFactory() } returns viewFactory
    }
    val retained = RetainedActivity(Screens(emptySet()), component)

    // Сохранённые Router и View удержали бы старую Activity.
    given(name = "Router и View созданы до поворота") {
        retained.createRouter(
            holder,
            closer,
            logger,
        )
        retained.createView(stack)
        shouldReturnTest(expected = SECOND_ROUTER, options = TestOptions(name = "Router новый")) {
            retained.createRouter(
                holder,
                closer,
                logger,
            )
        }
        shouldReturnTest(expected = SECOND_VIEW, options = TestOptions(name = "View новая")) {
            retained.createView(stack)
        }
    }
})
