package io.github.nakulov.strata.dagger.stack

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.HostDefaultProvider
import androidx.compose.runtime.LocalHostDefaultProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.dagger.graph.makeAppComponent
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class RememberStackSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val factory = makeAppComponent(probe = mockk()).getMainStack()
    val owner = createStackOwner()
    val stacks = mutableListOf<StrataStack>()
    val host = mockk<HostDefaultProvider>()

    given(name = "содержимое окна") {
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        stacks += rememberStack(factory)
                    }
                }
                waitForIdle()
            }
            then {
                stacks shouldContainExactly listOf(factory.getOrCreate(owner))
            }
        }
    }

    // Владельца по умолчанию даёт сама сцена теста: без него она — как содержимое вне окна.
    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет LocalViewModelStoreOwner: вызови rememberStack внутри setContent у Activity или внутри Window",
    ) {
        every { host.getHostDefault<ViewModelStoreOwner?>(any()) } returns null
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalHostDefaultProvider provides host) {
                    rememberStack(factory)
                }
            }
            waitForIdle()
        }
    }
})
