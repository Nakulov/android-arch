package user.app

import dagger.Component
import user.history.api.HistoryContract

// Только для проверки: набор экранов, из которого собран стек, и контракт. Сам стек их не показывает.
@Component(modules = [StrataAppModule::class])
internal interface RoutesComponent {

    fun stackComponents(): MainStackComponent.Factory

    fun getHistoryContract(): HistoryContract
}
