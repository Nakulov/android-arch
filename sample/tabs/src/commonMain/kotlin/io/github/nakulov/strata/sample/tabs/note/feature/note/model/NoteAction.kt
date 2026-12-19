package io.github.nakulov.strata.sample.tabs.note.feature.note.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface NoteAction : Action {

    data object Close : NoteAction, Wish
}
