package user.history

import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

@Component(modules = [HistoryEntryModule::class])
interface HistoryComponent {

    fun screens(): Set<ScreenFactory<*>>
}
