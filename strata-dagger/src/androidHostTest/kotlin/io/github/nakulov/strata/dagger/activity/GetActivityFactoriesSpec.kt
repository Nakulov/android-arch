package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class GetActivityFactoriesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val factories = mockk<ActivityFactories>()
    val application = mockk<InjectedApplication> {
        every { activityFactories } returns factories
    }

    shouldReturnTest(expected = factories) {
        getActivityFactories(application)
    }
    // Строка вместо Application: настоящий в host-тесте не создать, а имя класса в тексте берётся так же.
    shouldThrowWithMessageTest<IllegalStateException>(
        message = "String не реализует InjectedApplication: добавь его и отдай activityFactories из компонента с " +
            "@StrataApp",
    ) {
        getActivityFactories(application = "")
    }
})
