package io.github.nakulov.strata.dagger.activity

import dagger.MembersInjector
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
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
import io.mockk.verifySequence

private const val FIRST_ACTIVITY = "Activity до поворота"
private const val SECOND_ACTIVITY = "Activity после поворота"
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
    val membersInjector = mockk<MembersInjector<String>>(relaxUnitFun = true)
    val component = mockk<ActivityComponent<String, String, String, String>> {
        every { getRouterFactory() } returns routerFactory
        every { getViewFactory() } returns viewFactory
        every { getMembersInjector() } returns membersInjector
    }
    val retained = RetainedActivity(Screens(emptySet()), component)

    given(name = "поля Activity заполнены до поворота и после") {
        `when` {
            retained.inject(FIRST_ACTIVITY)
            retained.inject(SECOND_ACTIVITY)
            then {
                verifySequence {
                    membersInjector.injectMembers(FIRST_ACTIVITY)
                    membersInjector.injectMembers(SECOND_ACTIVITY)
                }
            }
        }
    }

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
