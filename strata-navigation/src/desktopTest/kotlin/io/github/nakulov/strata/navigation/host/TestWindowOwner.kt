package io.github.nakulov.strata.navigation.host

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
import androidx.lifecycle.enableSavedStateHandles

// Исключение KT-TEST-6: владелец окна для теста — как у окна CMP (ComposeContainer.desktop.kt:146,211): своё
// хранилище ViewModel и SavedStateRegistry с SavedStateHandle. Lifecycle без проверки потока — тест не на главном.
@OptIn(InternalComposeUiApi::class)
fun createTestWindowOwner(): DefaultArchitectureComponentsOwner {
    val owner = DefaultArchitectureComponentsOwner(enforceMainThread = false)
    owner.enableSavedStateHandles()
    return owner
}
