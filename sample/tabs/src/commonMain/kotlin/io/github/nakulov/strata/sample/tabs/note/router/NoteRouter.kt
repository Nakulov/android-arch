package io.github.nakulov.strata.sample.tabs.note.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router заметки: снимает свою запись без результата.
internal class NoteRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<NoteNavigation, NoteActions>(
    navigationClass = NoteNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: NoteNavigation) {
        when (news) {
            is NoteNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
