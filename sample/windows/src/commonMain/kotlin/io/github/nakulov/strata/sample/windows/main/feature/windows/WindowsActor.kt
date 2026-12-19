package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.windows.handler.PassThroughHandler
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState

internal class WindowsActor : Actor<WindowsAction, WindowsState, WindowsAction>() {

    init {
        handle(PassThroughHandler<WindowsAction.ChangeText>())
        handle(PassThroughHandler<WindowsAction.ShowDialog>())
        handle(PassThroughHandler<WindowsAction.OpenPage>())
        handle(PassThroughHandler<WindowsAction.OpenWindow>())
    }
}
