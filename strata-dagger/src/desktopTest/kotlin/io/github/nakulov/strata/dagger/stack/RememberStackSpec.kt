package io.github.nakulov.strata.dagger.stack

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.HostDefaultProvider
import androidx.compose.runtime.LocalHostDefaultProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.dagger.graph.makeAppComponent
import io.github.nakulov.strata.dagger.graph.suggestions.StackWindow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

// Main настоящий, как в StackHolderSpec: подписчики onClose ждут следующей задачи главного потока, как в приложении.
@OptIn(ExperimentalTestApi::class)
class RememberStackSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val component = makeAppComponent(probe)
    val factory = component.getMainStack()
    val owner = createStackOwner()
    val stacks = mutableListOf<StrataStack>()
    val host = mockk<HostDefaultProvider>()
    val isOpen = mutableStateOf(value = true)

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

    given(name = "окно с общим объектом закрыто") {
        `when` {
            // Как у окна desktop: в одной задаче главного потока оно очищает хранилище, а затем убирает содержимое.
            // Здесь содержимое убирает конец runComposeUiTest.
            withContext(Dispatchers.Main) {
                runComposeUiTest {
                    setContent { StackWindow(owner, component) }
                    waitForIdle()
                    owner.viewModelStore
                        .clear()
                }
                // Пропускает вперёд задачи, которые уже ждут главного потока.
                yield()
            }
            then {
                verifySequence {
                    probe.onCreated(SESSION_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onReleased(VIEW_MODEL_PART)
                    probe.onReleased(SESSION_PART)
                }
            }
        }
    }

    given(name = "содержимое окна создано заново при живом владельце") {
        `when` {
            runComposeUiTest {
                setContent {
                    if (isOpen.value) {
                        StackWindow(owner, component)
                    }
                }
                waitForIdle()
                isOpen.value = false
                waitForIdle()
                isOpen.value = true
                waitForIdle()
                isOpen.value = false
                waitForIdle()
            }
            then {
                // Общий объект один и не закрыт. ViewModel экрана навигация отпускает вместе с содержимым: это не
                // поворот Activity.
                verifySequence {
                    probe.onCreated(SESSION_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onReleased(VIEW_MODEL_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onReleased(VIEW_MODEL_PART)
                }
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
