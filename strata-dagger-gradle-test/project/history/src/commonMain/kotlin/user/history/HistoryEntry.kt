package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView

@ScreenEntry
internal val historyEntry = createScreenEntry<HistoryRoute, PlainView, HistoryViewModel>()
