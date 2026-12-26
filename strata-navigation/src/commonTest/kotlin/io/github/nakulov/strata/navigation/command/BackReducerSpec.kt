package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.makeFlowRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class BackReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val popReducer = mockk<PopReducer> {
        every { pop(makeBackFeedTarget(), result = null) } returns makeBackPopped()
        every { pop(makeBackRootTarget(), result = null) } returns makeBackPopped()
        every { pop(makeBackProfileRootTarget(), result = null) } returns makeBackPopped()
        every { pop(makeBackDeepProfileTarget(), result = null) } returns makeBackPopped()
        every { pop(makeBackNestedOuterTarget(), result = null) } returns makeBackPopped()
    }
    val screens = mockk<Screens>()
    val reducer = BackReducer(popReducer, screens)

    withGivens(
        nameFn = { case -> "Назад, ${case.arg2}: ${case.arg1}" },
        case(
            arg1 = "первый стек, два экрана",
            arg2 = StackBack.ToStart,
            arg3 = makeBackDeepFeedState(),
            arg4 = makeBackPopped(),
        ),
        case(
            arg1 = "второй стек, первый экран",
            arg2 = StackBack.ToStart,
            arg3 = makeBackProfileState(),
            arg4 = makeBackStartTabApplied(),
        ),
        case(
            arg1 = "первый стек, первый экран",
            arg2 = StackBack.ToStart,
            arg3 = makeBackFeedRootState(),
            arg4 = makeBackPopped(),
        ),
        case(
            arg1 = "один экран без контейнера",
            arg2 = StackBack.ToStart,
            arg3 = makeHomeOnlyState(),
            arg4 = makeRejected(BACK_AT_ROOT_MESSAGE),
        ),
        case(
            arg1 = "второй стек, два экрана",
            arg2 = StackBack.Close,
            arg3 = makeBackDeepProfileState(),
            arg4 = makeBackPopped(),
        ),
        case(
            arg1 = "второй стек, первый экран",
            arg2 = StackBack.Close,
            arg3 = makeBackProfileState(),
            arg4 = makeBackPopped(),
        ),
        case(
            arg1 = "второй стек, контейнер в корне",
            arg2 = StackBack.Close,
            arg3 = makeBackOnlyTabsState(),
            arg4 = makeRejected(BACK_AT_ROOT_MESSAGE),
        ),
    ) { name, stackBack, state, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            every { screens.getStackBack(TestRoute.Tabs) } returns stackBack
            reducer.back(state)
        }
    }
    withGivens(
        nameFn = { case -> "Назад из вложенного контейнера: ${case.arg1}" },
        case(
            arg1 = "вложенный закрывается, внешний возвращает на первый стек",
            arg2 = StackBack.Close,
            arg3 = StackBack.ToStart,
            arg4 = makeBackNestedStartApplied(),
        ),
        case(
            arg1 = "вложенный возвращает на первый стек, внешний закрывается",
            arg2 = StackBack.ToStart,
            arg3 = StackBack.Close,
            arg4 = makeBackNestedInnerApplied(),
        ),
        case(
            arg1 = "закрываются оба",
            arg2 = StackBack.Close,
            arg3 = StackBack.Close,
            arg4 = makeBackPopped(),
        ),
    ) { name, innerBack, outerBack, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            every { screens.getStackBack(makeFlowRoute()) } returns innerBack
            every { screens.getStackBack(TestRoute.Tabs) } returns outerBack
            reducer.back(makeBackNestedState())
        }
    }
})
