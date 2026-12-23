package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val historyEntry = screenEntry<HistoryRoute, PlainView, PlainViewModel>()
