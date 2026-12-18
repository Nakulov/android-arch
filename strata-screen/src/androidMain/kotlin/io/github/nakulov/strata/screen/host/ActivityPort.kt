package io.github.nakulov.strata.screen.host

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.strata.screen.visibility.HideReasonSource

// Activity для связки: хранилище фич, lifecycle и причины скрытия — только здесь; связка проверяется без Activity.
internal interface ActivityPort {

    val lifecycle: Lifecycle

    fun getSavedStateHandle(): SavedStateHandle

    fun getHideReasonSource(): HideReasonSource

    fun observeLifecycle(eventConsumer: (Lifecycle.Event) -> Unit)
}
