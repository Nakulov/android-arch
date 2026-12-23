package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val searchEntry = screenEntry<SearchRoute, PlainView, PlainViewModel>()
