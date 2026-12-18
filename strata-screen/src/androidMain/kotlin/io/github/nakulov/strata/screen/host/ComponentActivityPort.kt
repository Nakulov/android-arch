package io.github.nakulov.strata.screen.host

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.screen.visibility.HideReasonSource
import io.github.nakulov.strata.screen.visibility.createActivityHideReasonSource

// Обёртка над ComponentActivity для связки: системные вызовы — только здесь.
internal class ComponentActivityPort(
    private val activity: ComponentActivity,
) : ActivityPort {

    override val lifecycle: Lifecycle
        get() = activity.lifecycle

    // createSavedStateHandle работает только в фабрике ViewModel — хранилище фич берётся отдельной ViewModel
    // Activity, как у экрана записи.
    override fun getSavedStateHandle(): SavedStateHandle {
        val factory = viewModelFactory { initializer { SavedStateHolder(createSavedStateHandle()) } }
        return ViewModelProvider.create(activity, factory)
            .get(SavedStateHolder::class)
            .handle
    }

    override fun getHideReasonSource(): HideReasonSource {
        return createActivityHideReasonSource(activity)
    }

    override fun observeLifecycle(eventConsumer: (Lifecycle.Event) -> Unit) {
        activity.lifecycle.addObserver(LifecycleEventObserver { _, event -> eventConsumer(event) })
    }
}
