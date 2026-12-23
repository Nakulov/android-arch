package io.github.nakulov.strata.dagger.screen

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(StrataDaggerGeneratedApi::class)
class NoNavigationModuleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    shouldReturnTest(expected = NoNavigationRouter::class, options = TestOptions(name = "готовый Router")) {
        NoNavigationModule.provideRouters()
            .create(navigator = mockk(), logger = mockk())::class
    }
})
