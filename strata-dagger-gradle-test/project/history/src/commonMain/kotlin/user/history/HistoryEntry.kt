package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView

@ScreenEntry
internal val historyEntry = screenEntry<HistoryRoute, PlainView, HistoryViewModel>()
