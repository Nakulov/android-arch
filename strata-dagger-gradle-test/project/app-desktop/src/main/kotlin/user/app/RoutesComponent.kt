package user.app

import dagger.Component
import user.history.api.HistoryContract

// Только для проверки: наборы экранов, из которых собраны стеки, и контракт. Сами стеки их не показывают.
@Component(modules = [StrataAppModule::class])
internal interface RoutesComponent {

    fun getMainComponents(): MainStackComponent.Factory

    fun getSuggestComponents(): SuggestStackComponent.Factory

    fun getHistoryContract(): HistoryContract
}
