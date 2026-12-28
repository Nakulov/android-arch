package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.FEED_ID
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.INNER_FEED_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeCoveredTreeState
import io.github.nakulov.strata.navigation.makeNestedTreeState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

// Одна спека на CommandReducer: по given на команду, поэтому класс длиннее порога; подавление разрешил пользователь.
@Suppress("LargeClass")
class CommandReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val pushReducer = mockk<PushReducer>()
    val popReducer = mockk<PopReducer>()
    val stackReducer = mockk<StackReducer>()
    val stackTrimmer = mockk<StackTrimmer>()
    val reducer = CommandReducer(
        pushReducer = pushReducer,
        popReducer = popReducer,
        stackReducer = stackReducer,
        stackTrimmer = stackTrimmer,
    )
    val state = makeCommandTreeState()
    val pop = NavigationCommand.Pop()
    val onSelfPop = NavigationCommand.OnSelf(command = pop)

    withGivens(
        nameFn = { case -> "источник: ${case.arg1}" },
        case(arg1 = COMMAND_MISSING_ID, arg2 = makeRejected(SOURCE_GONE_MESSAGE)),
        case(arg1 = HOME_ID, arg2 = makeRejected(SOURCE_NOT_ON_TOP_MESSAGE)),
    ) { entryId, expected ->
        shouldReturnTest(expected) {
            reducer.reduceFrom(
                state,
                entryId,
                pop,
            )
        }
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "источник во вкладке — её стек")) {
        every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeFirstApplied()
        reducer.reduceFrom(
            state,
            ITEM_ID,
            pop,
        )
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Push")) {
        val command = NavigationCommand.Push(route = TestRoute.Picker)
        every { pushReducer.push(makeCommandRootTarget(), command) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), command)
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Replace")) {
        val command = NavigationCommand.Replace(route = TestRoute.Picker)
        every { pushReducer.replace(makeCommandRootTarget(), command) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), command)
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "NewStack")) {
        val command = NavigationCommand.NewStack(routes = listOf(TestRoute.Picker))
        every { pushReducer.newStack(makeCommandRootTarget(), command) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), command)
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "PopTo")) {
        val command = NavigationCommand.PopTo(routeClass = TestRoute.Home::class)
        every { popReducer.popTo(makeCommandRootTarget(), command) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), command)
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "SelectStack")) {
        every { stackReducer.selectStack(makeCommandRootTarget(), TestRoute.Feed) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.SelectStack(stack = TestRoute.Feed))
    }
    val hostPush = NavigationCommand.Push(route = TestRoute.Picker)
    val hostPopToMissing = NavigationCommand.Push(route = TestRoute.Picker, ifExists = IfExists.PopTo)
    val hostMoveMissing = NavigationCommand.Push(route = TestRoute.Picker, ifExists = IfExists.MoveToTop)
    val hostAddOpened = NavigationCommand.Push(route = TestRoute.Home, ifExists = IfExists.Add)
    withGivens(
        nameFn = { case -> "Push держателя — открывший хост: ${case.arg1}" },
        case(
            arg1 = hostPush,
            arg2 = makeCommandRootTarget(),
            arg3 = hostPush,
        ),
        case(
            arg1 = NavigationCommand.Sequence(commands = listOf(hostPush)),
            arg2 = makeCommandRootTarget(),
            arg3 = hostPush,
        ),
        case(
            arg1 = NavigationCommand.OnRoot(command = hostPush),
            arg2 = makeCommandRootTarget(),
            arg3 = hostPush,
        ),
        case(
            arg1 = NavigationCommand.OnChild(command = hostPush),
            arg2 = makeCommandFeedTarget(),
            arg3 = hostPush,
        ),
        // OnParent из корня невыполним: уровень выше есть только после OnChild.
        case(
            arg1 = NavigationCommand.OnChild(command = NavigationCommand.OnParent(command = hostPush)),
            arg2 = makeCommandRootTarget(),
            arg3 = hostPush,
        ),
        case(
            arg1 = hostPopToMissing,
            arg2 = makeCommandRootTarget(),
            arg3 = hostPopToMissing,
        ),
        case(
            arg1 = hostMoveMissing,
            arg2 = makeCommandRootTarget(),
            arg3 = hostMoveMissing,
        ),
        case(
            arg1 = hostAddOpened,
            arg2 = makeCommandRootTarget(),
            arg3 = hostAddOpened,
        ),
    ) { command, target, push ->
        every {
            pushReducer.pushAbove(
                target = target,
                command = push,
                boundaryIndex = PopReducer.NOT_FOUND,
                openerId = PopReducer.HOST_OPENER_ID,
            )
        } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceFromHost(state, command)
        }
    }
    // Home уже в корне: команда вернётся к нему, его результат по-прежнему ждёт тот, кто его открыл.
    withGivens(
        nameFn = { case -> "Push держателя на открытый экран — открывший прежний: ${case.arg1}" },
        case(arg1 = IfExists.PopTo),
        case(arg1 = IfExists.MoveToTop),
    ) { ifExists ->
        val command = NavigationCommand.Push(route = TestRoute.Home, ifExists = ifExists)
        every { pushReducer.push(makeCommandRootTarget(), command) } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceFromHost(state, command)
        }
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Pop держателя — корневой стек")) {
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
        reducer.reduceFromHost(state, pop)
    }
    withGivens(
        nameFn = { case -> "${case.arg1} из вкладки" },
        case(arg1 = NavigationCommand.OnParent(command = NavigationCommand.Pop())),
        case(arg1 = NavigationCommand.OnRoot(command = NavigationCommand.Pop())),
    ) { command ->
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceAt(makeCommandFeedTarget(), command)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = ON_PARENT_AT_ROOT_MESSAGE) {
        reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.OnParent(command = NavigationCommand.Pop()))
    }
    shouldReturnTest(
        expected = makeFirstApplied(),
        options = TestOptions(name = "OnChild — активный стек контейнера"),
    ) {
        every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeFirstApplied()
        reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.OnChild(command = NavigationCommand.Pop()))
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = ON_CHILD_NOT_CONTAINER_MESSAGE) {
        reducer.reduceAt(makeCommandFeedTarget(), NavigationCommand.OnChild(command = NavigationCommand.Pop()))
    }
    shouldReturnTest(
        expected = makeSequenceApplied(),
        options = TestOptions(name = "Sequence: OnChild после SelectStack — в выбранную вкладку"),
    ) {
        val push = NavigationCommand.Push(route = TestRoute.Picker)
        every { stackReducer.selectStack(makeCommandRootTarget(), TestRoute.Profile) } returns makeProfileApplied()
        every { pushReducer.push(makeCommandProfileTarget(), push) } returns makeSecondApplied()
        reducer.reduceAt(makeCommandRootTarget(), makeSelectProfileThenStepSequence())
    }
    shouldReturnTest(expected = makeSequenceApplied(), options = TestOptions(name = "Sequence: шаги по очереди")) {
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
        every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeSecondApplied()
        reducer.reduceAt(makeCommandRootTarget(), makeTwoPopsSequence())
    }
    shouldReturnTest(expected = makeSequenceApplied(), options = TestOptions(name = "Sequence на вкладке")) {
        every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeFirstApplied()
        every { popReducer.pop(makeHomeOnlyFeedTarget(), result = null) } returns makeSecondApplied()
        reducer.reduceAt(makeCommandFeedTarget(), makeTwoPopsSequence())
    }
    shouldReturnTest(
        expected = makeSequenceApplied(),
        options = TestOptions(name = "Sequence: PopTo источника, следующий шаг — по адресу"),
    ) {
        val popTo = NavigationCommand.PopTo(routeClass = TestRoute.Feed::class)
        val push = NavigationCommand.Push(route = TestRoute.Picker)
        every { popReducer.popTo(makeCommandFeedTarget(), popTo) } returns makeFirstApplied()
        every { pushReducer.push(makeHomeOnlyFeedTarget(), push) } returns makeSecondApplied()
        reducer.reduceFrom(
            state,
            ITEM_ID,
            NavigationCommand.Sequence(commands = listOf(popTo, push)),
        )
    }
    shouldReturnTest(
        expected = makeSequenceApplied(),
        options = TestOptions(name = "Sequence: OnRoot не сдвигает адрес следующего шага"),
    ) {
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
        every { popReducer.pop(makeHomeOnlyFeedTarget(), result = null) } returns makeSecondApplied()
        reducer.reduceAt(makeCommandFeedTarget(), makeOnRootThenPopSequence())
    }
    shouldReturnTest(
        expected = makeSequenceApplied(),
        options = TestOptions(name = "Sequence: OnParent от адреса вкладки"),
    ) {
        every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeTreeApplied()
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeSecondApplied()
        reducer.reduceAt(makeCommandFeedTarget(), makePopThenOnParentSequence())
    }
    shouldReturnTest(
        expected = makeRejected(SOURCE_NOT_ON_TOP_MESSAGE),
        options = TestOptions(name = "источник во вкладке под экраном корня"),
    ) {
        reducer.reduceFrom(
            makeCoveredTreeState(),
            ITEM_ID,
            pop,
        )
    }
    withGivens(
        nameFn = { case -> "OnSelf: ${case.arg1}" },
        case(
            arg1 = "источник под экраном своего стека",
            arg2 = makeCommandFeedTarget(),
            arg3 = FEED_ID,
        ),
        case(
            arg1 = "источник на вершине",
            arg2 = makeCommandFeedTarget(),
            arg3 = ITEM_ID,
        ),
        case(
            arg1 = "фоновая вкладка без экрана сверху",
            arg2 = makeBackgroundFeedTarget(),
            arg3 = FEED_ID,
        ),
    ) { _, target, entryId ->
        every {
            stackTrimmer.trimAbove(
                target,
                entryId,
                pop,
            )
        } returns makeHomeOnlyRootTarget()
        every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceFrom(
                target.state,
                entryId,
                onSelfPop,
            )
        }
    }
    shouldReturnTest(
        expected = makeRejected(REJECTED_WARNING),
        options = TestOptions(name = "OnSelf: вложенная команда отклонена — отказ"),
    ) {
        every {
            stackTrimmer.trimAbove(
                makeCommandFeedTarget(),
                FEED_ID,
                pop,
            )
        } returns makeHomeOnlyRootTarget()
        every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeRejected(REJECTED_WARNING)
        reducer.reduceFrom(
            state,
            FEED_ID,
            onSelfPop,
        )
    }
    withGivens(
        nameFn = { case -> "OnSelf отклонён: ${case.arg1}" },
        case(
            arg1 = "источника нет в дереве",
            arg2 = COMMAND_MISSING_ID,
            arg3 = makeRejected(SOURCE_GONE_MESSAGE),
        ),
        case(
            arg1 = "над вкладками экран корня",
            arg2 = FEED_ID,
            arg3 = makeRejected(SOURCE_STACK_COVERED_MESSAGE),
        ),
    ) { _, entryId, expected ->
        shouldReturnTest(expected) {
            reducer.reduceFrom(
                makeCoveredTreeState(),
                entryId,
                onSelfPop,
            )
        }
    }

    val onTopPush = NavigationCommand.Push(route = TestRoute.Picker)
    withGivens(
        nameFn = { case -> "OnTop: ${case.arg1}" },
        case(
            arg1 = TargetStack.Self,
            arg2 = makeCommandFeedTarget(),
            arg3 = ON_TOP_FEED_BOUNDARY,
        ),
        case(
            arg1 = TargetStack.Parent,
            arg2 = makeCommandRootTarget(),
            arg3 = ON_TOP_TABS_BOUNDARY,
        ),
        case(
            arg1 = TargetStack.Root,
            arg2 = makeCommandRootTarget(),
            arg3 = ON_TOP_TABS_BOUNDARY,
        ),
    ) { stack, target, boundaryIndex ->
        every {
            pushReducer.pushAbove(
                target = target,
                command = onTopPush,
                boundaryIndex = boundaryIndex,
                openerId = FEED_ID,
            )
        } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceFrom(
                state,
                FEED_ID,
                NavigationCommand.OnTop(push = onTopPush, stack = stack),
            )
        }
    }
    withGivens(
        nameFn = { case -> "OnTop во вложенном контейнере: ${case.arg1}" },
        case(
            arg1 = TargetStack.Parent,
            arg2 = makeCommandNestedParentTarget(),
        ),
        case(
            arg1 = TargetStack.Root,
            arg2 = makeCommandNestedRootTarget(),
        ),
    ) { stack, target ->
        every {
            pushReducer.pushAbove(
                target = target,
                command = onTopPush,
                boundaryIndex = ON_TOP_TABS_BOUNDARY,
                openerId = INNER_FEED_ID,
            )
        } returns makeFirstApplied()
        shouldReturnTest(expected = makeFirstApplied()) {
            reducer.reduceFrom(
                makeNestedTreeState(),
                INNER_FEED_ID,
                NavigationCommand.OnTop(push = onTopPush, stack = stack),
            )
        }
    }
    withGivens(
        nameFn = { case -> "OnTop от ${case.arg2}: ${case.arg3}" },
        case(
            arg1 = makeCommandTreeState(),
            arg2 = COMMAND_MISSING_ID,
            arg3 = makeRejected(SOURCE_GONE_MESSAGE),
        ),
        case(
            arg1 = makeCoveredTreeState(),
            arg2 = FEED_ID,
            arg3 = makeRejected(ON_TOP_STACK_COVERED_MESSAGE),
        ),
        case(
            arg1 = makeCommandOpenedTreeState(),
            arg2 = FEED_ID,
            arg3 = makeRejected(ON_TOP_ALREADY_OPEN_MESSAGE),
        ),
    ) { treeState, entryId, expected ->
        shouldReturnTest(expected) {
            reducer.reduceFrom(
                treeState,
                entryId,
                NavigationCommand.OnTop(push = onTopPush),
            )
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = ON_TOP_PARENT_AT_ROOT_MESSAGE) {
        reducer.reduceFrom(
            state,
            HOME_ID,
            NavigationCommand.OnTop(push = onTopPush, stack = TargetStack.Parent),
        )
    }
    withGivens(
        nameFn = { case -> "Sequence: отказ на шаге ${case.arg1}" },
        case(
            arg1 = 1,
            arg2 = makeRejected(REJECTED_WARNING),
            arg3 = makeSecondApplied(),
        ),
        case(
            arg1 = 2,
            arg2 = makeFirstApplied(),
            arg3 = makeRejected(REJECTED_WARNING),
        ),
    ) { _, first, second ->
        every { popReducer.pop(makeCommandRootTarget(), result = null) } returns first
        every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns second
        shouldReturnTest(expected = makeRejected(REJECTED_WARNING)) {
            reducer.reduceAt(makeCommandRootTarget(), makeTwoPopsSequence())
        }
    }
    shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "закрытие записи во вкладке")) {
        every {
            popReducer.dropEntry(
                target = makeCommandFeedTarget(),
                index = CLOSED_ITEM_INDEX,
                result = makeCommandPickedResult(),
            )
        } returns makeFirstApplied()
        reducer.closeEntry(
            state,
            ITEM_ID,
            makeCommandPickedResult(),
        )
    }
    withGivens(
        nameFn = { case -> "закрытие записи: ${case.arg1}, результат: ${case.arg2}" },
        case(
            arg1 = COMMAND_MISSING_ID,
            arg2 = makeCommandPickedResult(),
            arg3 = makeRejected(CLOSED_ENTRY_GONE_MESSAGE),
        ),
        case(
            arg1 = COMMAND_MISSING_ID,
            arg2 = null,
            arg3 = makeRejected(CLOSED_ENTRY_GONE_MESSAGE),
        ),
        case(
            arg1 = HOME_ID,
            arg2 = makeCommandPickedResult(),
            arg3 = makeRejected(CLOSED_ENTRY_FIRST_MESSAGE),
        ),
        case(
            arg1 = HOME_ID,
            arg2 = null,
            arg3 = makeRejected(CLOSED_ENTRY_FIRST_MESSAGE),
        ),
    ) { entryId, result, expected ->
        shouldReturnTest(expected) {
            reducer.closeEntry(
                state,
                entryId,
                result,
            )
        }
    }
})
