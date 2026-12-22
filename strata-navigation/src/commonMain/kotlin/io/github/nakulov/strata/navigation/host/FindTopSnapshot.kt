package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshot
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshotKey

internal fun Scene<Route>.findTopSnapshot(): EntrySnapshot? {
    return entries.last()
        .metadata[EntrySnapshotKey]
}
