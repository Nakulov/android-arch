package io.github.nakulov.strata.navigation.test.process

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.enableSavedStateHandles
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.savedstate.SavedState
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import androidx.savedstate.savedState

// Окно одного процесса: хранит всё, что процесс теряет, и сохраняет то, что получит следующий. Готового способа на
// десктопе нет: StateRestorationTester из Compose там не реализован (CMP-7992).
internal class ProcessWindow(
    savedRegistry: SavedState? = null,
    savedValues: Map<String, List<Any?>>? = null,
) : ViewModelStoreOwner,
    SavedStateRegistryOwner,
    HasDefaultViewModelProviderFactory {

    override val viewModelStore: ViewModelStore = ViewModelStore()
    override val lifecycle: Lifecycle
        get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry
        get() = controller.savedStateRegistry

    // Фабрику передаёт тот, кто создаёт ViewModel; окно нужно ради ключей SavedStateHandle.
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {}
    override val defaultViewModelCreationExtras: CreationExtras
        get() = createExtras()

    // Без проверки потока: тест не на главном.
    private val lifecycleRegistry = LifecycleRegistry.createUnsafe(this)
    private val controller = SavedStateRegistryController.create(this)
    private val valuesRegistry = SaveableStateRegistry(restoredValues = savedValues, canBeSaved = { _ -> true })

    init {
        controller.performAttach()
        enableSavedStateHandles()
        controller.performRestore(savedRegistry)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    @Composable
    fun Content(contentAction: @Composable () -> Unit) {
        CompositionLocalProvider(
            LocalViewModelStoreOwner provides this,
            LocalSavedStateRegistryOwner provides this,
            LocalLifecycleOwner provides this,
            LocalSaveableStateRegistry provides valuesRegistry,
            content = contentAction,
        )
    }

    fun recreate(): ProcessWindow {
        val savedRegistry = savedState()
        controller.performSave(savedRegistry)
        return ProcessWindow(savedRegistry, valuesRegistry.performSave())
    }

    private fun createExtras(): CreationExtras {
        val extras = MutableCreationExtras()
        extras[SAVED_STATE_REGISTRY_OWNER_KEY] = this
        extras[VIEW_MODEL_STORE_OWNER_KEY] = this
        return extras
    }
}
