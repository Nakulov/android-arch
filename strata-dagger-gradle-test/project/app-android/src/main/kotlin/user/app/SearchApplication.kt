package user.app

import android.app.Application
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.InjectedApplication

// Из манифеста релиза R8 приходит сюда, а отсюда — в граф: без Application экраны никто не использует.
internal class SearchApplication :
    Application(),
    InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
