package user.search

import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

// Свой компонент модуля. Такой же есть в history: созданные Dagger классы в Android-приложении не должны повториться.
@Component(modules = [SearchEntryModule::class])
interface SearchComponent {

    fun screens(): Set<ScreenFactory<*>>
}
