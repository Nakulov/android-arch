package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
import kotlinx.serialization.serializer

// Название и глубина не сохраняются: они приходят из маршрута страницы.
internal class PageSaver : Saver<PageState, PageSaved>(serializer<PageSaved>()) {

    override fun save(state: PageState): PageSaved {
        return PageSaved(count = state.count)
    }

    override fun restore(initial: PageState, saved: PageSaved): PageState {
        return initial.copy(count = saved.count)
    }
}
