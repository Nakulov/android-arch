package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.ForeignResult
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
class ScreensSpec : BehaviorSpec({
    val screens = makeRegisteredScreens()

    shouldThrowWithMessageTest<IllegalArgumentException>(message = DUPLICATE_HOME_MESSAGE) {
        Screens(setOf(makeHomeScreen(), makeHomeScreen()))
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = UNREGISTERED_ITEM_MESSAGE) {
        screens.requireFactory(makeScreensItemRoute())
    }
    // Пояснение даёт тот, кто собрал экраны: ядро не знает, почему экрана нет.
    shouldThrowWithMessageTest<IllegalStateException>(message = EXPLAINED_ITEM_MESSAGE) {
        makeExplainedScreens().requireFactory(makeScreensItemRoute())
    }
    shouldReturnTest(expected = null) {
        screens.findStacks(TestRoute.Home)
    }
    shouldReturnTest(expected = StackBack.Close) {
        Screens(setOf(makeCloseContainer())).getStackBack(TestRoute.Tabs)
    }
    shouldReturnTest(expected = Unit) {
        screens.requireDeclaredResult(TestRoute.Picker, makeScreensPickedResult())
    }
    withGivens(
        nameFn = { case -> "необъявленный результат: ${case.arg1}" },
        case(arg1 = TestRoute.Home, arg2 = makeScreensPickedResult()),
        case(arg1 = TestRoute.Picker, arg2 = ForeignResult),
    ) { route, result ->
        shouldThrowExactlyTest<IllegalStateException> {
            screens.requireDeclaredResult(route, result)
        }
    }
    shouldReturnTest(expected = makePickerRouteSerializer()) {
        screens.serializersModule
            .getPolymorphic(baseClass = Route::class, value = TestRoute.Picker)
    }
    shouldReturnTest(expected = makePickedResultSerializer()) {
        screens.serializersModule
            .getPolymorphic(baseClass = NavigationResult::class, value = makeScreensPickedResult())
    }
})
