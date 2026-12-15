package io.github.nakulov.strata.navigation.host

import androidx.lifecycle.LifecycleOwner
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.CommandResult

interface HostEvents {

    fun onBack(result: CommandResult)

    fun onResult(result: NavigationResult?)

    fun onExecuted(result: CommandResult)

    fun onShown(label: String, count: Int)

    fun onViewModelCleared(label: String)

    fun onDialogDismissed()

    fun onAppBack()

    fun onParentViewModel(label: String, parentLabel: String)

    fun onHostLifecycleOwner(owner: LifecycleOwner?)
}
