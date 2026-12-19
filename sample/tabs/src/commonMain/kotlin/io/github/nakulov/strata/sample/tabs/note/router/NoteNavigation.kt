package io.github.nakulov.strata.sample.tabs.note.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface NoteNavigation : NavigationNews {

    data object Closed : NoteNavigation
}
