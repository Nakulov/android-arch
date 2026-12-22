package io.github.nakulov.strata.navigation.host.transition

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.makeFlowRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class TransitionSelectorSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val hostTransitions = makeSelectorTransitions()
    val itemTransitions = makeSelectorTransitions()
    val pickerTransitions = makeSelectorTransitions()
    val flowTransitions = makeSelectorTransitions()
    val registeredScreens = mockk<Screens> {
        every { requireFactory(any()).transitions } returns null
        every { requireFactory(makeSelectorItemRoute()).transitions } returns itemTransitions
        every { requireFactory(TestRoute.Picker).transitions } returns pickerTransitions
        every { requireFactory(makeFlowRoute()).transitions } returns flowTransitions
    }
    val holder = mockk<NavigationHolder> {
        every { screens } returns registeredScreens
    }
    val selector = TransitionSelector(holder, hostTransitions)

    withGivens(
        nameFn = { case -> "открытие: ${case.arg1}" },
        case(
            arg1 = "экран",
            arg2 = makeHomeSnapshot(),
            arg3 = makeItemSnapshot(),
            arg4 = itemTransitions.forwardFunction,
        ),
        case(
            arg1 = "экран поверх экрана со своим переходом",
            arg2 = makeItemSnapshot(),
            arg3 = makePickerOverItemSnapshot(),
            arg4 = pickerTransitions.forwardFunction,
        ),
        case(
            arg1 = "замена экрана",
            arg2 = makeItemSnapshot(),
            arg3 = makePickerInsteadSnapshot(),
            arg4 = pickerTransitions.forwardFunction,
        ),
        case(
            arg1 = "замена на экран без своего перехода",
            arg2 = makeItemSnapshot(),
            arg3 = makeProfileSnapshot(),
            arg4 = hostTransitions.forwardFunction,
        ),
        case(
            arg1 = "экран только закрыт — часть закрытия",
            arg2 = makeItemSnapshot(),
            arg3 = makeHomeSnapshot(),
            arg4 = itemTransitions.backwardFunction,
        ),
        case(
            arg1 = "новый стек",
            arg2 = makeItemSnapshot(),
            arg3 = makePickerStackSnapshot(),
            arg4 = pickerTransitions.forwardFunction,
        ),
        case(
            arg1 = "контейнер, а не его шаг",
            arg2 = makeHomeSnapshot(),
            arg3 = makeFlowSecondStepSnapshot(),
            arg4 = flowTransitions.forwardFunction,
        ),
        case(
            arg1 = "вложенный контейнер",
            arg2 = makeFeedTabOnlySnapshot(),
            arg3 = makeFlowInTabSnapshot(),
            arg4 = flowTransitions.forwardFunction,
        ),
        case(
            arg1 = "шаг внутри контейнера",
            arg2 = makeFlowFirstStepSnapshot(),
            arg3 = makeFlowSecondStepSnapshot(),
            arg4 = itemTransitions.forwardFunction,
        ),
        case(
            arg1 = "смена вкладки и экран на ней",
            arg2 = makeFeedTabOnlySnapshot(),
            arg3 = makeItemTabSnapshot(),
            arg4 = itemTransitions.forwardFunction,
        ),
        case(
            arg1 = "только смена вкладки",
            arg2 = makeFeedTabSnapshot(),
            arg3 = makeItemTabSnapshot(),
            arg4 = hostTransitions.forwardFunction,
        ),
        case(
            arg1 = "экран без своего перехода",
            arg2 = makeHomeSnapshot(),
            arg3 = makeProfileSnapshot(),
            arg4 = hostTransitions.forwardFunction,
        ),
        case(
            arg1 = "у прежней записи нет снимка",
            arg2 = null,
            arg3 = makeItemSnapshot(),
            arg4 = hostTransitions.forwardFunction,
        ),
        case(
            arg1 = "у новой записи нет снимка",
            arg2 = makeHomeSnapshot(),
            arg3 = null,
            arg4 = hostTransitions.forwardFunction,
        ),
    ) { name, initial, target, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            selector.selectForward(initial, target)
        }
    }
    withGivens(
        nameFn = { case -> "закрытие: ${case.arg1}" },
        case(
            arg1 = "экран",
            arg2 = makeItemSnapshot(),
            arg3 = makeHomeSnapshot(),
            arg4 = itemTransitions.backwardFunction,
        ),
        case(
            arg1 = "экран открыт — часть открытия",
            arg2 = makeHomeSnapshot(),
            arg3 = makeItemSnapshot(),
            arg4 = itemTransitions.forwardFunction,
        ),
        case(
            arg1 = "экран поверх экрана со своим переходом",
            arg2 = makePickerOverItemSnapshot(),
            arg3 = makeItemSnapshot(),
            arg4 = pickerTransitions.backwardFunction,
        ),
        case(
            arg1 = "несколько экранов — верхний",
            arg2 = makePickerOverItemSnapshot(),
            arg3 = makeHomeSnapshot(),
            arg4 = pickerTransitions.backwardFunction,
        ),
        case(
            arg1 = "контейнер на втором шаге",
            arg2 = makeFlowSecondStepSnapshot(),
            arg3 = makeHomeSnapshot(),
            arg4 = flowTransitions.backwardFunction,
        ),
        case(
            arg1 = "экран без своего перехода",
            arg2 = makeProfileSnapshot(),
            arg3 = makeHomeSnapshot(),
            arg4 = hostTransitions.backwardFunction,
        ),
    ) { name, initial, target, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            selector.selectBackward(initial, target)
        }
    }
    withGivens(
        nameFn = { case -> "жест «назад»: ${case.arg1}" },
        case(
            arg1 = "экран",
            arg2 = makeItemSnapshot(),
            arg3 = makeHomeSnapshot().state,
            arg4 = itemTransitions.predictiveBackFunction,
        ),
        case(
            arg1 = "контейнер на первом шаге",
            arg2 = makeFlowFirstStepSnapshot(),
            arg3 = makeHomeSnapshot().state,
            arg4 = flowTransitions.predictiveBackFunction,
        ),
        case(
            arg1 = "экран без своего перехода",
            arg2 = makeProfileSnapshot(),
            arg3 = makeHomeSnapshot().state,
            arg4 = hostTransitions.predictiveBackFunction,
        ),
        case(
            arg1 = "возвращаться некуда",
            arg2 = makeItemSnapshot(),
            arg3 = null,
            arg4 = hostTransitions.predictiveBackFunction,
        ),
    ) { name, initial, stateAfterBack, expected ->
        every { holder.findStateAfterBack(initial.state) } returns stateAfterBack
        shouldReturnTest(expected, options = TestOptions(name)) {
            selector.selectPredictiveBack(initial)
        }
    }
    shouldReturnTest(
        expected = hostTransitions.predictiveBackFunction,
        options = TestOptions(name = "жест «назад»: у записи нет снимка"),
    ) {
        selector.selectPredictiveBack(initial = null)
    }
})
