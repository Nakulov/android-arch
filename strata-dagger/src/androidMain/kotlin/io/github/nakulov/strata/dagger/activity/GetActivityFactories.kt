package io.github.nakulov.strata.dagger.activity

// Any, а не Application: настоящий Application в host-тестах не создать.
internal fun getActivityFactories(application: Any): ActivityFactories {
    val injected = checkNotNull(application as? InjectedApplication) {
        val name = application::class.simpleName
        "$name не реализует InjectedApplication: добавь его и отдай activityFactories из компонента с @StrataApp"
    }
    return injected.activityFactories
}
