package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModel
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot

// То, что у Activity переживает поворот: экраны её стека и компонент, из которого она берёт свои части. Router и View
// здесь не хранятся, а создаются на каждый вызов: они держат Activity, которую поворот пересоздаёт.
@OptIn(StrataDaggerGeneratedApi::class)
internal class RetainedActivity<V, VM, ROUTER, ACTIVITY>(
    val screens: Screens,
    private val component: ActivityComponent<V, VM, ROUTER, ACTIVITY>,
) : ViewModel() {

    // Саму Activity здесь не сохраняем: после поворота осталась бы старая.
    fun inject(activity: ACTIVITY) {
        component.getMembersInjector()
            .injectMembers(activity)
    }

    fun createViewModel(): VM {
        return component.createViewModel()
    }

    fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER {
        return component.getRouterFactory()
            .create(
                holder,
                closer,
                logger,
            )
    }

    fun createView(stack: StackSlot): V {
        return component.getViewFactory()
            .create(stack)
    }
}
