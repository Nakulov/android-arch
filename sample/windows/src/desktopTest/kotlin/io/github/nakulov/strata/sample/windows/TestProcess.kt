package io.github.nakulov.strata.sample.windows

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

// Исключение KT-TEST-6: процесс приложения в тесте — своё хранилище ViewModel и сохранённое состояние. Перезапуск
// отдаёт новому процессу только сохранённое, как система после убийства процесса. StateRestorationTester из Compose
// на десктопе не реализован (CMP-7992).
class TestProcess(
    saved: Map<String, List<Any?>>,
) : ViewModelStoreOwner {

    override val viewModelStore: ViewModelStore = ViewModelStore()

    private val registry = SaveableStateRegistry(restoredValues = saved, canBeSaved = { _ -> true })

    @Composable
    fun Content(contentAction: @Composable () -> Unit) {
        CompositionLocalProvider(
            LocalViewModelStoreOwner provides this,
            LocalSaveableStateRegistry provides registry,
        ) {
            contentAction()
        }
    }

    fun restart(): TestProcess {
        return TestProcess(saved = registry.performSave())
    }
}
