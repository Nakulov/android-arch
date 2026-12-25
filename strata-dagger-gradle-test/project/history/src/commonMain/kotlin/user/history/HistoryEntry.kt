package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import user.history.main.HistoryScreen

@ScreenEntry
internal val historyEntry = createCustomScreenEntry<HistoryRoute, HistoryScreen>()
