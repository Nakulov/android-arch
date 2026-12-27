package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.dagger.graph.makeAppComponent
import io.github.nakulov.strata.dagger.graph.makeResultsRoute
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.mockk

class StackFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = makeAppComponent(probe = mockk())
    val owner = createStackOwner()
    val stack = component.getMainStack()
        .getOrCreate(owner)

    withGivens(
        nameFn = { case -> "стек от новой фабрики: ${case.arg1}" },
        case(
            arg1 = "тот же владелец — тот же стек",
            arg2 = owner,
            arg3 = beTheSameInstanceAs(stack),
        ),
        case(
            arg1 = "другой владелец — новый стек",
            arg2 = createStackOwner(),
            arg3 = beTheSameInstanceAs(stack).invert(),
        ),
    ) { name, stackOwner, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            component.getMainStack()
                .getOrCreate(stackOwner)
        }
    }

    shouldReturnTest(
        expected = beTheSameInstanceAs(stack).invert(),
        options = TestOptions(name = "другой стек у того же владельца"),
    ) {
        component.getSuggestionsStack()
            .getOrCreate(owner)
    }

    withGivens(
        nameFn = { case -> "маршрут, которого нет в стеке: ${case.arg1}" },
        case(
            arg1 = "объявлен в другом стеке",
            arg2 = component.getSuggestionsStack(),
            arg3 = makeResultsRoute(),
            arg4 = RESULTS_IN_MAIN_MESSAGE,
        ),
        case(
            arg1 = "объявлен в двух других стеках",
            arg2 = makeTwoStacksFactory(),
            arg3 = makeResultsRoute(),
            arg4 = RESULTS_IN_TWO_STACKS_MESSAGE,
        ),
        case(
            arg1 = "объявлен в стеке с тем же именем из другого пакета",
            arg2 = makeSameNameFactory(),
            arg3 = makeResultsRoute(),
            arg4 = RESULTS_IN_SAME_NAME_MESSAGE,
        ),
        case(
            arg1 = "не объявлен",
            arg2 = component.getSuggestionsStack(),
            arg3 = SearchRoute.Undeclared,
            arg4 = UNDECLARED_MESSAGE,
        ),
    ) { _, factory, route, message ->
        shouldThrowWithMessageTest<IllegalStateException>(message) {
            val suggestions = factory.getOrCreate(owner)
            testNavigationHolder(
                suggestions.screens,
                route,
                logger = mockk(),
            )
        }
    }
})
