package io.github.nakulov.strata.navigation.host.transition

import androidx.navigation3.runtime.NavMetadataKey

// Ключ снимка в метаданных записи: по нему хост выбирает переход между двумя сценами.
internal object EntrySnapshotKey : NavMetadataKey<EntrySnapshot>
