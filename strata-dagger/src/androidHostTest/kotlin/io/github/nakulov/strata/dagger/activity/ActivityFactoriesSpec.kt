package io.github.nakulov.strata.dagger.activity

import androidx.activity.ComponentActivity
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(StrataDaggerGeneratedApi::class, ExperimentalCoroutinesApi::class)
class ActivityFactoriesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Стек закрывается отдельной задачей главного потока: диспетчер выполняет её, только когда попросят.
    val mainDispatcher = StandardTestDispatcher()
    Dispatchers.setMain(mainDispatcher)
    afterSpec { Dispatchers.resetMain() }

    val activityClass = ComponentActivity::class.java
    val activityComponent = mockk<ActivityComponent<*, *, *, *>> {
        every { createViewModel() } returns ACTIVITY_VIEW_MODEL
    }
    val componentFactory = mockk<ActivityComponentFactory> {
        every { create(ACTIVITY_PARAMS) } returns activityComponent
    }
    val stackComponent = mockk<ActivityStackComponent> {
        every { getScreens() } returns emptySet()
        every { getActivityFactories() } returns mapOf(activityClass to componentFactory)
    }
    val lifecycle = slot<StackLifecycle>()
    val componentFunction = mockk<(StackLifecycle) -> ActivityStackComponent> {
        every { this@mockk(capture(lifecycle)) } returns stackComponent
    }
    val stackFactory = StackFactory(
        MainStack::class,
        stacksByRoute = emptyMap(),
        componentFunction,
    )
    val factories = ActivityFactories(mapOf(activityClass.name to stackFactory))
    val paramsSupplier = mockk<() -> Any> {
        every { this@mockk() } returns ACTIVITY_PARAMS
    }
    val owner = makeOwner()
    val retained = factories.getOrCreate(
        activityClass,
        owner,
        paramsSupplier,
    )

    shouldReturnTest(expected = ACTIVITY_VIEW_MODEL, options = TestOptions(name = "ViewModel из компонента Activity")) {
        retained.createViewModel()
    }

    given(name = "стек того же владельца") {
        val stack = stackFactory.getOrCreate(owner)
        shouldReturnTest(
            expected = beTheSameInstanceAs(stack.screens),
            options = TestOptions(name = "экраны — из этого стека"),
        ) {
            retained.screens
        }
    }

    withGivens(
        nameFn = { case -> "повторный вызов: ${case.arg1}" },
        case(
            arg1 = "тот же владелец — части прежние",
            arg2 = owner,
            arg3 = beTheSameInstanceAs(retained),
        ),
        case(
            arg1 = "другой владелец — части новые",
            arg2 = makeOwner(),
            arg3 = beTheSameInstanceAs(retained).invert(),
        ),
    ) { name, partsOwner, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            factories.getOrCreate(
                activityClass,
                partsOwner,
                paramsSupplier,
            )
        }
    }

    given(name = "поворот: второй вызов у того же владельца") {
        `when` {
            factories.getOrCreate(
                activityClass,
                owner,
                paramsSupplier,
            )
            then {
                verifySequence {
                    paramsSupplier()
                    componentFactory.create(ACTIVITY_PARAMS)
                }
            }
        }
    }

    given(name = "Activity закрыта") {
        val releaseConsumer = mockk<(String) -> Unit>(relaxed = true)
        lifecycle.captured
            .onClose { releaseConsumer(STACK_PART) }
        retained.addCloseable { releaseConsumer(ACTIVITY_PART) }
        `when` {
            owner.viewModelStore
                .clear()
            mainDispatcher.scheduler
                .advanceUntilIdle()
            then {
                verifySequence {
                    releaseConsumer(ACTIVITY_PART)
                    releaseConsumer(STACK_PART)
                }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "ComponentActivity нет в графе приложения: подключи к нему модуль, где она лежит",
    ) {
        ActivityFactories(emptyMap()).getOrCreate(
            activityClass,
            owner,
            paramsSupplier,
        )
    }
})
