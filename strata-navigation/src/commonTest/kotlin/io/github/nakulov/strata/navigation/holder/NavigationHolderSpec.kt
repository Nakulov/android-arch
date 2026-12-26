package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.BackReducer
import io.github.nakulov.strata.navigation.command.CommandReducer
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.NavigationStateCodec
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.flow.first

class NavigationHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val commandReducer = mockk<CommandReducer>()
    val backReducer = mockk<BackReducer>()
    val nextState = makeHolderNextState()
    val codec = mockk<NavigationStateCodec> {
        every { encode(nextState) } returns HOLDER_ENCODED
    }
    val screens = mockk<Screens>()
    val holder = NavigationHolder(
        screens = screens,
        initialState = makeHolderStartState(),
        commandReducer = commandReducer,
        backReducer = backReducer,
        codec = codec,
        logger = logger,
    )

    given(name = "команда приложения применена") {
        every {
            commandReducer.reduceFromHost(makeHolderStartState(), makeHolderCommand())
        } returns makeHolderApplied()
        `when` {
            val result = holder.execute(makeHolderCommand())
            then {
                result shouldBe CommandResult.Executed
                holder.state
                    .value shouldBe makeHolderNextState()
                verifySequence { logger.warn(HOLDER_WARNING) }
            }
        }
    }
    given(name = "команда приложения отклонена") {
        every {
            commandReducer.reduceFromHost(makeHolderStartState(), makeHolderCommand())
        } returns makeHolderRejected()
        `when` {
            val result = holder.execute(makeHolderCommand())
            then {
                result shouldBe CommandResult.NotExecuted
                holder.state
                    .value shouldBe makeHolderStartState()
                verifySequence { logger.warn(HOLDER_REJECTED) }
            }
        }
    }
    given(name = "«назад»") {
        every { backReducer.back(makeHolderStartState()) } returns makeHolderBackApplied()
        `when` {
            val result = holder.back()
            then {
                result shouldBe CommandResult.Executed
                holder.state
                    .value shouldBe makeHolderNextState()
                confirmVerified(logger)
            }
        }
    }
    given(name = "«назад» отклонено") {
        every { backReducer.back(makeHolderStartState()) } returns makeHolderRejected()
        `when` {
            val result = holder.back()
            then {
                result shouldBe CommandResult.NotExecuted
                holder.state
                    .value shouldBe makeHolderStartState()
                verifySequence { logger.warn(HOLDER_REJECTED) }
            }
        }
    }
    withGivens(
        nameFn = { case -> "«назад» без предпросмотра: ${case.arg1}" },
        case(arg1 = "откроется предыдущая запись", arg2 = makeHolderBackApplied(), arg3 = false),
        case(arg1 = "откроется другая запись", arg2 = makeHolderOtherApplied(), arg3 = true),
        case(arg1 = "возвращаться некуда", arg2 = makeHolderRejected(), arg3 = false),
    ) { name, reduction, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            every { backReducer.back(makeHolderStartState()) } returns reduction
            holder.isBackWithoutPreview(makeHolderStartState())
        }
    }
    withGivens(
        nameFn = { case -> "дерево после «назад»: ${case.arg1}" },
        case(arg1 = "запись снята", arg2 = makeHolderBackApplied(), arg3 = makeHolderNextState()),
        case(arg1 = "возвращаться некуда", arg2 = makeHolderRejected(), arg3 = null),
    ) { name, reduction, expected ->
        shouldReturnTest<NavigationState?>(expected, options = TestOptions(name)) {
            every { backReducer.back(makeHolderStartState()) } returns reduction
            holder.findStateAfterBack(makeHolderStartState())
        }
    }
    given(name = "проверка «назад» при возможном «назад»") {
        every { backReducer.back(makeHolderStartState()) } returns makeHolderBackApplied()
        `when` {
            holder.isBackWithoutPreview(makeHolderStartState())
            then {
                holder.state
                    .value shouldBe makeHolderStartState()
            }
        }
    }
    given(name = "проверка «назад» на корне") {
        every { backReducer.back(makeHolderStartState()) } returns makeHolderRejected()
        `when` {
            holder.isBackWithoutPreview(makeHolderStartState())
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "команда от записи отклонена") {
        every {
            commandReducer.reduceFrom(
                makeHolderStartState(),
                HOLDER_TOP_ID,
                makeHolderCommand(),
            )
        } returns makeHolderRejected()
        `when` {
            val result = holder.createNavigator(HOLDER_TOP_ID)
                .execute(makeHolderCommand())
            then {
                result shouldBe CommandResult.NotExecuted
                holder.state
                    .value shouldBe makeHolderStartState()
                verifySequence { logger.warn(HOLDER_REJECTED) }
            }
        }
    }
    given(name = "результат записи, которой нет в дереве") {
        val receiver = holder.createResultReceiver(HOLDER_MISSING_ID)
        `when` {
            val result = receiver.takeResult()
            then {
                result shouldBe null
                holder.state
                    .value shouldBe makeHolderStartState()
            }
        }
    }
    given(name = "команда от записи") {
        every {
            commandReducer.reduceFrom(
                makeHolderStartState(),
                HOLDER_TOP_ID,
                makeHolderCommand(),
            )
        } returns makeHolderBackApplied()
        `when` {
            val result = holder.createNavigator(HOLDER_TOP_ID)
                .execute(makeHolderCommand())
            then {
                result shouldBe CommandResult.Executed
                holder.state
                    .value shouldBe makeHolderNextState()
            }
        }
    }
    given(name = "результат записи забирают дважды") {
        val resultHolder = NavigationHolder(
            screens = screens,
            initialState = makeHolderResultState(),
            commandReducer = commandReducer,
            backReducer = backReducer,
            codec = codec,
            logger = logger,
        )
        val receiver = resultHolder.createResultReceiver(HOLDER_HOME_ID)
        `when` {
            val first = receiver.takeResult()
            val second = receiver.takeResult()
            then {
                first shouldBe makeHolderPickedResult()
                second shouldBe null
                resultHolder.state
                    .value shouldBe makeHolderNextState()
            }
        }
    }
    given(name = "результат ждёт, пока его не заберут") {
        val resultHolder = NavigationHolder(
            screens = screens,
            initialState = makeHolderResultState(),
            commandReducer = commandReducer,
            backReducer = backReducer,
            codec = codec,
            logger = logger,
        )
        val receiver = resultHolder.createResultReceiver(HOLDER_HOME_ID)
        `when` {
            val isPendingBefore = receiver.hasPendingResult
                .first()
            receiver.takeResult()
            val isPendingAfter = receiver.hasPendingResult
                .first()
            then {
                isPendingBefore shouldBe true
                isPendingAfter shouldBe false
            }
        }
    }
    given(name = "результат хоста забирают дважды") {
        val hostHolder = NavigationHolder(
            screens = screens,
            initialState = makeHolderHostResultState(),
            commandReducer = commandReducer,
            backReducer = backReducer,
            codec = codec,
            logger = logger,
        )
        val receiver = hostHolder.createHostResultReceiver()
        `when` {
            val isPendingBefore = receiver.hasPendingResult
                .first()
            val first = receiver.takeResult()
            val second = receiver.takeResult()
            val isPendingAfter = receiver.hasPendingResult
                .first()
            then {
                isPendingBefore shouldBe true
                first shouldBe makeHolderPickedResult()
                second shouldBe null
                isPendingAfter shouldBe false
            }
        }
    }
    given(name = "запись закрыта с результатом") {
        every {
            commandReducer.closeEntry(
                makeHolderStartState(),
                HOLDER_TOP_ID,
                makeHolderPickedResult(),
            )
        } returns makeHolderApplied()
        `when` {
            holder.createEntryCloseConsumer(HOLDER_TOP_ID)
                .invoke(makeHolderPickedResult())
            then {
                holder.state
                    .value shouldBe makeHolderNextState()
                verifySequence { logger.warn(HOLDER_WARNING) }
            }
        }
    }
    shouldReturnTest(expected = HOLDER_ENCODED) {
        holder.encodeState(nextState)
    }
})
