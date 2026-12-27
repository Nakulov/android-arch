package io.github.nakulov.strata.sample.dagger.app.desktop.fixture

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.enableSavedStateHandles

// Исключение KT-TEST-6: владелец окна для теста — как у окна CMP, своё хранилище ViewModel и SavedStateRegistry.
// Lifecycle без проверки потока — тест не на главном.
@OptIn(InternalComposeUiApi::class)
fun createWindowOwner(): ViewModelStoreOwner {
    val owner = DefaultArchitectureComponentsOwner(enforceMainThread = false)
    owner.enableSavedStateHandles()
    return owner
}
