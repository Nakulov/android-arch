package user.app

import dagger.Component

// Только для проверки: набор экранов, из которого собран стек. Сам стек его не показывает.
@Component(modules = [StrataAppModule::class])
internal interface RoutesComponent {

    fun stackComponents(): MainStackComponent.Factory
}
