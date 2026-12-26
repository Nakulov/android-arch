package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class CreateNavigationHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val idSupplier = mockk<() -> String> {
        every { this@mockk() } returns CREATE_HOLDER_CREATED_ID
    }

    shouldReturnTest(expected = makeCreateHolderCreatedState()) {
        createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = null,
            logger = logger,
            idSupplier = idSupplier,
        )
            .state
            .value
    }
    shouldReturnTest(expected = makeCreateHolderSavedState()) {
        createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = CREATE_HOLDER_SAVED_JSON,
            logger = logger,
        )
            .state
            .value
    }
    withGivens(
        nameFn = { case -> "OnSelf от списка: ${case.arg1}" },
        case(
            arg1 = "Add пересоздаёт деталь",
            arg2 = CREATE_HOLDER_DETAIL_JSON,
            arg3 = makeCreateHolderDetailOnSelf(IfExists.Add),
            arg4 = CREATE_HOLDER_CREATED_ID,
        ),
        case(
            arg1 = "PopTo оставляет деталь",
            arg2 = CREATE_HOLDER_DETAIL_JSON,
            arg3 = makeCreateHolderDetailOnSelf(IfExists.PopTo),
            arg4 = CREATE_HOLDER_DETAIL_ID,
        ),
        case(
            arg1 = "MoveToTop оставляет деталь",
            arg2 = CREATE_HOLDER_DETAIL_JSON,
            arg3 = makeCreateHolderDetailOnSelf(IfExists.MoveToTop),
            arg4 = CREATE_HOLDER_DETAIL_ID,
        ),
        case(
            arg1 = "список на вершине — как обычный Push",
            arg2 = CREATE_HOLDER_SAVED_JSON,
            arg3 = makeCreateHolderDetailOnSelf(IfExists.Add),
            arg4 = CREATE_HOLDER_CREATED_ID,
        ),
        case(
            arg1 = "Sequence — шаги по очереди после снятия детали",
            arg2 = CREATE_HOLDER_DETAIL_JSON,
            arg3 = makeCreateHolderSequenceOnSelf(),
            arg4 = CREATE_HOLDER_CREATED_ID,
        ),
        case(
            arg1 = "OnRoot внутри — после снятия детали",
            arg2 = CREATE_HOLDER_DETAIL_JSON,
            arg3 = makeCreateHolderRootOnSelf(),
            arg4 = CREATE_HOLDER_CREATED_ID,
        ),
    ) { _, savedText, command, detailId ->
        val holder = createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = savedText,
            logger = logger,
            idSupplier = idSupplier,
        )
        `when` {
            val result = holder.createNavigator(CREATE_HOLDER_SAVED_ID)
                .execute(command)
            then {
                result shouldBe CommandResult.Executed
                holder.state
                    .value shouldBe makeCreateHolderDetailState(detailId)
            }
        }
    }
    given(name = "OnSelf от записи, которой нет в дереве") {
        val holder = createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = CREATE_HOLDER_DETAIL_JSON,
            logger = logger,
            idSupplier = idSupplier,
        )
        `when` {
            val result = holder.createNavigator(CREATE_HOLDER_MISSING_ID)
                .execute(makeCreateHolderDetailOnSelf(IfExists.Add))
            then {
                result shouldBe CommandResult.NotExecuted
                holder.state
                    .value shouldBe makeCreateHolderDetailState(CREATE_HOLDER_DETAIL_ID)
                verifySequence { logger.warn(any()) }
            }
        }
    }
    withGivens(
        nameFn = { case -> "сохранённое дерево не читается: ${case.arg1}" },
        case(arg1 = "неизвестный маршрут", arg2 = CREATE_HOLDER_BROKEN_JSON),
        case(arg1 = "прежние ключи контейнера", arg2 = CREATE_HOLDER_OLD_KEYS_JSON),
    ) { _, savedText ->
        `when` {
            val holder = createNavigationHolder(
                screens = makeCreateHolderScreens(),
                start = TestRoute.Home,
                savedText = savedText,
                logger = logger,
                idSupplier = idSupplier,
            )
            then {
                holder.state
                    .value shouldBe makeCreateHolderCreatedState()
                verifySequence { logger.warn(any()) }
            }
        }
    }
})
