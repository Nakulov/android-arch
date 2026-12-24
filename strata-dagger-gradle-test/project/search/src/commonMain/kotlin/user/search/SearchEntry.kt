package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.search.main.viewmodel.SearchViewModel
import user.shared.PlainView

@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, PlainView, SearchViewModel>()
