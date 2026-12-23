package user.search

import dagger.Component
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.kotest.core.spec.style.BehaviorSpec
import user.history.HistoryEntryModule

class SearchGraphSpec : BehaviorSpec({
    val component = DaggerSearchGraphSpec_GraphComponent.create()

    shouldReturnTest(expected = 2, options = TestOptions(name = "граф теста создаёт экраны search и history")) {
        component.screens()
            .size
    }
}) {

    // Маленький граф в тесте модуля. Для экрана history ему нужен shared, который history прячет за implementation.
    @Component(modules = [SearchEntryModule::class, HistoryEntryModule::class])
    interface GraphComponent {

        fun screens(): Set<ScreenFactory<*>>
    }
}
