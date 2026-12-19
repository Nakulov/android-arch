package io.github.nakulov.strata.navigation.holder

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.log.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Возвращает держатель навигации Activity или окна. При первом вызове создаёт его, дальше отдаёт тот же.
 *
 * ### Когда
 * Держатель нужен вне композиции: открыть экран по ссылке в `onNewIntent` или по уведомлению. В композиции удобнее
 * `rememberNavigationHolder`.
 *
 * ### Как работает
 * После убийства процесса стек восстанавливается. Если его не удалось прочитать, например маршрута больше нет в
 * [screens], стек начинается со [start], а в лог пишется предупреждение.
 *
 * @param owner Activity или окно; кроме ViewModel он должен хранить и сохранённое состояние (`SavedStateRegistryOwner`)
 * @param screens экраны приложения
 * @param start маршрут первого экрана; не используется, если стек восстановлен
 * @param logger куда держатель пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
 * `System.err` на десктопе
 * @return держатель, общий для всех вызовов с этим [owner]; остальные параметры повторного вызова не действуют
 */
public fun navigationHolder(
    owner: ViewModelStoreOwner,
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger = createPlatformLogger(),
): NavigationHolder {
    val factory = viewModelFactory {
        initializer {
            NavigationHolderViewModel(
                handle = createSavedStateHandle(),
                screens = screens,
                start = start,
                logger = logger,
            )
        }
    }
    return ViewModelProvider.create(owner, factory)
        .get(NavigationHolderViewModel::class)
        .holder
}
