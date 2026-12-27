package io.github.nakulov.strata.dagger.graph

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.graph.suggestions.SuggestionsStack
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface ResultsAppComponent {

    fun getMainStack(): StackFactory<MainStack>

    fun getSuggestionsStack(): StackFactory<SuggestionsStack>

    // Вложенный вопреки KT-CLASS-9: Dagger требует объявлять фабрику внутри компонента.
    @Component.Factory
    interface Factory {

        fun create(@BindsInstance probe: PartsProbe): ResultsAppComponent
    }
}
