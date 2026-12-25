package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.StackBack
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

// Одна спека на StrataNavHost: по given на сценарий хоста, поэтому класс длиннее порога.
@Suppress("LargeClass")
@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class StrataNavHostSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val events = mockk<HostEvents>(relaxUnitFun = true)
    val pickerScreens = makeHostScreens(events, makeOpenPickerCommand())
    val itemScreens = makeHostScreens(events, makeOpenItemCommand())
    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val pickerHolder = createDetachedNavigationHolder(
        pickerScreens,
        TestRoute.Home,
        logger,
    )
    val itemHolder = createDetachedNavigationHolder(
        itemScreens,
        TestRoute.Home,
        logger,
    )
    val tabsHolder = createDetachedNavigationHolder(
        makeHostTabsScreens(events),
        TestRoute.Tabs,
        logger,
    )
    val shellHolder = createDetachedNavigationHolder(
        makeHostShellScreens(events),
        TestRoute.Tabs,
        logger,
    )
    val composeDialogHolder = createDetachedNavigationHolder(
        makeHostComposeDialogScreens(events),
        TestRoute.Home,
        logger,
    )
    val backInput = HostBackInput()
    val ownCalls = mutableSetOf<String>()

    given(name = "экран открывает диалог и забирает его результат") {
        excludeRecords {
            events.equals(any())
            events.onShown(any(), any())
            events.onViewModelCleared(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(pickerHolder) }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                onNodeWithText(HOST_PICKER_LABEL).performClick()
                onNodeWithText(HOST_HOME_LABEL).performClick()
            }
            then {
                verifySequence {
                    events.onResult(result = null)
                    events.onExecuted(CommandResult.Executed)
                    events.onResult(result = null)
                    events.onExecuted(CommandResult.Executed)
                    events.onResult(makeHostPickedResult())
                    events.onExecuted(CommandResult.Executed)
                }
            }
        }
    }
    given(name = "Esc над полноэкранной записью — «назад» NavDisplay") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(itemHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_SECOND_SHOW)
                    events.onViewModelCleared(HOST_ITEM_LABEL)
                }
            }
        }
    }
    given(name = "диалог закрыт касанием вне него") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(pickerHolder) }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                onAllNodes(isRoot())
                    .onFirst()
                    .performTouchInput { click(position = Offset.Zero) }
                waitForIdle()
                onNodeWithText(HOST_PICKER_LABEL).assertDoesNotExist()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PICKER_LABEL, count = HOST_FIRST_SHOW)
                    events.onViewModelCleared(HOST_PICKER_LABEL)
                }
            }
        }
    }
    given(name = "диалог закрыт по Esc") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(pickerHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
                onNodeWithText(HOST_PICKER_LABEL).assertDoesNotExist()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PICKER_LABEL, count = HOST_FIRST_SHOW)
                    events.onViewModelCleared(HOST_PICKER_LABEL)
                }
            }
        }
    }
    given(name = "обычный Compose Dialog на экране — «назад» закрывает только диалог") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(composeDialogHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
                onNodeWithText(HOST_COMPOSE_DIALOG_TEXT).assertDoesNotExist()
                onNodeWithText(HOST_ITEM_LABEL).assertExists()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onDialogDismissed()
                }
            }
        }
    }
    given(name = "«назад» на корне уходит платформе, а не держателю") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onViewModelCleared(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(itemHolder)
                }
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence { events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW) }
                confirmVerified(logger)
            }
        }
    }
    given(name = "обработчик приложения до хоста — «назад» на корне") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    AppBackHandler(events)
                    StrataNavHost(itemHolder)
                }
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onAppBack()
                }
            }
        }
    }
    given(name = "обработчик приложения до хоста — «назад» над записью уходит стеку") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    AppBackHandler(events)
                    StrataNavHost(itemHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_SECOND_SHOW)
                    events.onViewModelCleared(HOST_ITEM_LABEL)
                }
            }
        }
    }
    given(name = "вкладки переключены туда и обратно — фоновая вкладка сохраняет ViewModel и состояние") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(tabsHolder) }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_PROFILE_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_SECOND_SHOW)
                }
            }
        }
    }
    given(name = "«назад» на стартовой вкладке контейнера уходит платформе, а не держателю") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onViewModelCleared(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(tabsHolder)
                }
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence { events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW) }
                confirmVerified(logger)
            }
        }
    }
    given(name = "«назад» на корне контейнера с нестартовой вкладки — стартовая вкладка") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(tabsHolder)
                }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
                }
                confirmVerified(logger)
            }
        }
    }
    given(name = "жест «назад» со второго стека контейнера в корне — без предпросмотра") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(tabsHolder)
                }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                backInput.swipe(HOST_HALF_SWIPE)
                waitForIdle()
                onAllNodesWithText(HOST_FEED_LABEL).assertCountEquals(HOST_NO_NODES)
                backInput.back()
                waitForIdle()
                onNodeWithText(HOST_FEED_LABEL).assertExists()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
                }
            }
        }
    }
    withGivens(
        nameFn = { case -> "жест «назад» со второго стека контейнера над главным экраном: ${case.arg1}" },
        case(
            arg1 = StackBack.ToStart,
            arg2 = HOST_NO_NODES,
            arg3 = HOST_FEED_LABEL,
        ),
        case(
            arg1 = StackBack.Close,
            arg2 = HOST_ONE_NODE,
            arg3 = HOST_HOME_LABEL,
        ),
    ) { stackBack, previewedHomes, labelAfterBack ->
        val stackBackHolder = createDetachedNavigationHolder(
            makeHostStackBackScreens(events, stackBack),
            TestRoute.Home,
            logger,
        )
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onViewModelCleared(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(stackBackHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                backInput.swipe(HOST_HALF_SWIPE)
                waitForIdle()
                onAllNodesWithText(HOST_HOME_LABEL).assertCountEquals(previewedHomes)
                backInput.back()
                waitForIdle()
                onNodeWithText(labelAfterBack).assertExists()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(labelAfterBack, count = HOST_SECOND_SHOW)
                }
            }
        }
    }
    given(name = "свой обработчик «назад» экрана во втором стеке — раньше возврата на первый стек") {
        val ownBackHolder = createDetachedNavigationHolder(
            makeHostOwnBackScreens(events),
            TestRoute.Home,
            logger,
        )
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(ownBackHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onAppBack()
                }
            }
        }
    }
    given(name = "экран вкладки — внутри оболочки контейнера") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(shellHolder) }
                waitForIdle()
                onNode(hasText(HOST_FEED_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
            }
            then {
                verifySequence { events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW) }
            }
        }
    }
    given(name = "вкладка выбрана из оболочки — оболочка показывает новую активную вкладку") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(shellHolder) }
                onNodeWithText(HOST_FEED_TAB).performClick()
                waitForIdle()
                onNode(hasText(HOST_PROFILE_TAB) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
                onNode(hasText(HOST_PROFILE_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                }
            }
        }
    }
    given(name = "переход внутри вкладки во вложенный контейнер — экран в двух оболочках") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(shellHolder) }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                onNode(
                    hasText(HOST_ITEM_LABEL) and
                        hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG)) and
                        hasAnyAncestor(hasTestTag(HOST_INNER_SHELL_TAG)),
                ).assertExists()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                }
            }
        }
    }
    given(name = "диалог из вкладки — поверх, без оболочки") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(shellHolder) }
                onNodeWithText(HOST_FEED_TAB).performClick()
                waitForIdle()
                onNodeWithText(HOST_PROFILE_LABEL).performClick()
                waitForIdle()
                onNode(hasText(HOST_PROFILE_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
                onNodeWithText(HOST_PICKER_LABEL).assertExists()
                onNode(hasText(HOST_PICKER_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG)))
                    .assertDoesNotExist()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_PICKER_LABEL, count = HOST_FIRST_SHOW)
                }
            }
        }
    }
    given(name = "запись получает хранилище ближайшего контейнера") {
        val parentHolder = createDetachedNavigationHolder(
            makeHostParentScreens(events),
            TestRoute.Tabs,
            logger,
        )
        excludeRecords {
            events.equals(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(parentHolder) }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_ITEM_LABEL).assertExists()
            }
            then {
                verifySequence {
                    events.onParentViewModel(label = HOST_FEED_LABEL, parentLabel = HOST_OUTER_SHELL_LABEL)
                    events.onParentViewModel(label = HOST_ITEM_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
                }
            }
        }
    }
    given(name = "шаг и шаг-диалог мастера получают ViewModel оболочки контейнера") {
        val wizardHolder = createDetachedNavigationHolder(
            makeHostWizardScreens(events),
            TestRoute.Flow(itemId = HOST_ITEM_KEY),
            logger,
        )
        excludeRecords {
            events.equals(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(wizardHolder) }
                onNodeWithText(HOST_ITEM_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_PICKER_LABEL).assertExists()
            }
            then {
                verifySequence {
                    events.onParentViewModel(label = HOST_ITEM_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
                    events.onParentViewModel(label = HOST_PICKER_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
                }
            }
        }
    }
    given(name = "смена вкладки — уходящий экран посреди перехода в оболочке") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onShown(any(), any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                waitForIdle()
                mainClock.autoAdvance = false
                onNodeWithText(HOST_FEED_TAB).performClick()
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                onNode(hasText(HOST_FEED_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
            }
            then {
                confirmVerified(events)
            }
        }
    }
    withGivens(
        nameFn = { case -> "панель оболочки на месте посреди перехода: ${case.arg1}" },
        case(arg1 = "смена вкладки", arg2 = HOST_FEED_TAB),
        case(arg1 = "переход внутри вкладки", arg2 = HOST_FEED_LABEL),
    ) { _, clickedText ->
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onShown(any(), any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                waitForIdle()
                mainClock.autoAdvance = false
                onNodeWithText(clickedText).performClick()
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onFirst()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
                onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onLast()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
            }
            then {
                confirmVerified(events)
            }
        }
    }
    given(name = "переход во вложенном контейнере — панели обеих оболочек на месте") {
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
            events.onShown(any(), any())
        }
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
                mainClock.autoAdvance = false
                onNodeWithText(HOST_ITEM_LABEL).performClick()
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onFirst()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
                onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onLast()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
                onAllNodesWithTag(HOST_INNER_PANEL_TAG).onFirst()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
                onAllNodesWithTag(HOST_INNER_PANEL_TAG).onLast()
                    .assertLeftPositionInRootIsEqualTo(0.dp)
            }
            then {
                confirmVerified(events)
            }
        }
    }
    given(name = "два равных маршрута подряд — отдельные ViewModel и состояние") {
        val repeatedHolder = createDetachedNavigationHolder(
            makeRepeatedItemScreens(events),
            TestRoute.Home,
            logger,
        )
        excludeRecords {
            events.equals(any())
            events.onResult(any())
            events.onExecuted(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(repeatedHolder)
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_ITEM_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                    events.onShown(label = HOST_ITEM_LABEL, count = HOST_SECOND_SHOW)
                    events.onViewModelCleared(HOST_ITEM_LABEL)
                }
            }
        }
    }
    given(name = "свои переходы") {
        val calledTransitions = mutableSetOf<String>()
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(holder = itemHolder, transitions = makeHostTransitions(calledTransitions))
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                calledTransitions shouldBe makeCalledTransitions()
            }
        }
    }
    withGivens(
        nameFn = { case -> "свой переход — открытие и «назад»: ${case.arg1}" },
        case(arg1 = "экран", arg2 = makeOwnItemScreens(events, makeOwnTransitions(ownCalls))),
        case(arg1 = "контейнер", arg2 = makeOwnFlowScreens(events, makeOwnTransitions(ownCalls))),
    ) { _, ownScreens ->
        val ownHolder = createDetachedNavigationHolder(
            ownScreens,
            TestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(ownCalls))
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                ownCalls shouldBe makeCalledOwnTransitions()
            }
        }
    }
    given(name = "свой переход экрана — жест «назад» на полпути") {
        val calledTransitions = mutableSetOf<String>()
        val ownHolder = createDetachedNavigationHolder(
            makeOwnItemScreens(events, makeOwnTransitions(calledTransitions)),
            TestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    HostBackInputEffect(backInput)
                    StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(calledTransitions))
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                backInput.swipe(HOST_HALF_SWIPE)
                waitForIdle()
            }
            then {
                calledTransitions shouldBe makeCalledOwnGesture()
            }
        }
    }
    given(name = "диалог над экраном со своим переходом, закрыты оба — переход экрана") {
        val calledTransitions = mutableSetOf<String>()
        val ownHolder = createDetachedNavigationHolder(
            makeOwnDialogScreens(events, makeOwnTransitions(calledTransitions)),
            TestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(calledTransitions))
                }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                ownHolder.execute(makeOpenPickerCommand())
                waitForIdle()
                ownHolder.execute(makeCloseToHomeCommand())
                waitForIdle()
            }
            then {
                calledTransitions shouldBe makeCalledOwnTransitions()
            }
        }
    }
    given(name = "смена вкладки — переход хоста, а не экрана вкладки") {
        val calledTransitions = mutableSetOf<String>()
        val ownHolder = createDetachedNavigationHolder(
            makeOwnTabsScreens(events, makeOwnTransitions(calledTransitions)),
            TestRoute.Tabs,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(calledTransitions))
                }
                onNodeWithText(HOST_FEED_LABEL).performClick()
                waitForIdle()
            }
            then {
                calledTransitions shouldBe makeCalledTabTransitions()
            }
        }
    }
    given(name = "экран со своим переходом показан иначе — перехода нет") {
        val calledTransitions = mutableSetOf<String>()
        val strategies = mutableStateOf<List<SceneStrategy<Route>>>(listOf(PairSceneStrategy()))
        val ownHolder = createDetachedNavigationHolder(
            makeOwnItemScreens(events, makeOwnTransitions(calledTransitions)),
            TestRoute.Home,
            logger,
        )
        ownHolder.execute(makeOpenItemCommand())
        `when` {
            runComposeUiTest {
                setContent {
                    StrataNavHost(
                        holder = ownHolder,
                        sceneStrategies = strategies.value,
                        transitions = makeHostTransitions(calledTransitions),
                    )
                }
                waitForIdle()
                strategies.value = emptyList()
                waitForIdle()
            }
            then {
                calledTransitions shouldBe emptySet()
            }
        }
    }
    given(name = "контейнер открывается сбоку — оболочка едет вместе с шагом") {
        val flowHolder = createDetachedNavigationHolder(
            makeOwnFlowScreens(events, makeHostSlideTransitions()),
            TestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(flowHolder) }
                waitForIdle()
                mainClock.autoAdvance = false
                onNodeWithText(HOST_HOME_LABEL).performClick()
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                then {
                    val panelBounds = onNodeWithTag(HOST_INNER_PANEL_TAG).getUnclippedBoundsInRoot()
                    panelBounds.left shouldBeGreaterThan 0.dp
                    val stepBounds = onNodeWithText(HOST_ITEM_LABEL).getUnclippedBoundsInRoot()
                    stepBounds.left shouldBeGreaterThan 0.dp
                }
            }
        }
    }
    given(name = "контейнер закрывается со второго шага — оболочка едет вместе с шагом") {
        val flowHolder = createDetachedNavigationHolder(
            makeOwnFlowScreens(events, makeHostSlideTransitions()),
            TestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(flowHolder) }
                onNodeWithText(HOST_HOME_LABEL).performClick()
                waitForIdle()
                onNodeWithText(HOST_ITEM_LABEL).performClick()
                waitForIdle()
                mainClock.autoAdvance = false
                flowHolder.execute(makeCloseToHomeCommand())
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                then {
                    val panelBounds = onNodeWithTag(HOST_INNER_PANEL_TAG).getUnclippedBoundsInRoot()
                    panelBounds.left shouldBeLessThan 0.dp
                    val stepBounds = onNodeWithText(HOST_ITEM_LABEL).getUnclippedBoundsInRoot()
                    stepBounds.left shouldBeLessThan 0.dp
                }
            }
        }
    }
    given(name = "своя стратегия показа") {
        val strategy = PassSceneStrategy()
        `when` {
            runComposeUiTest {
                setContent {
                    StrataNavHost(holder = pickerHolder, sceneStrategies = listOf(strategy))
                }
                waitForIdle()
            }
            then {
                strategy.requestedSizes shouldBe makeOneEntryRequests()
            }
        }
    }
    given(name = "запись видит lifecycle владельца хоста, а не свой") {
        val hostOwner = mockk<LifecycleOwner>(relaxed = true)
        val lifecycleHolder = createDetachedNavigationHolder(
            makeHostLifecycleScreens(events),
            TestRoute.Home,
            logger,
        )
        excludeRecords { events.equals(any()) }
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                        StrataNavHost(lifecycleHolder)
                    }
                }
                waitForIdle()
            }
            then {
                verifySequence { events.onHostLifecycleOwner(hostOwner) }
            }
        }
    }
})
