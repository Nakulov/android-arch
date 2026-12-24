package user.app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
