package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModelStore
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

// Main настоящий, из kotlinx-coroutines-swing: у тестового Main.immediate тоже ставит задачу в очередь, и замену Main
// на Main.immediate спека бы не заметила.
@OptIn(StrataDaggerGeneratedApi::class)
class StackHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val lifecycle = StackLifecycle()
    val store = ViewModelStore()

    // Подписчик ждёт следующей задачи главного потока: к ней хранилище отпустило и экраны.
    given(name = "хранилище отпустило стек") {
        lifecycle.onClose { probe.onReleased(SHARED_OBJECT_PART) }
        store.put(key = "stack", viewModel = StackHolder(stack = mockk(), lifecycle))
        `when` {
            withContext(Dispatchers.Main) {
                store.clear()
                probe.onReleased(SCREENS_PART)
                // Пропускает вперёд задачи, которые уже ждут главного потока.
                yield()
            }
            then {
                verifySequence {
                    probe.onReleased(SCREENS_PART)
                    probe.onReleased(SHARED_OBJECT_PART)
                }
            }
        }
    }
})
