package user.app

import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import user.shared.SuggestStack

@StrataApp
@Component(modules = [StrataAppModule::class])
internal interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>

    fun getSuggestStack(): StackFactory<SuggestStack>

    fun getActivityFactories(): ActivityFactories
}
