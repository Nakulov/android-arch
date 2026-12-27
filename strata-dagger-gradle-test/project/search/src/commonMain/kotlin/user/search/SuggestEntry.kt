package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.search.main.viewmodel.SearchViewModel
import user.shared.PlainView
import user.shared.SuggestStack

// Тот же маршрут, что у searchEntry: в разных стеках это не повтор. Стек объявлен в другом модуле.
@ScreenEntry(stack = SuggestStack::class)
internal val suggestEntry = createScreenEntry<SearchRoute, PlainView, SearchViewModel>()
