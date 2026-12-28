package io.github.nakulov.strata.dagger.entry

import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Объявление маршрута, который открывает другую Activity и ждёт от неё результат. Создаётся функцией
 * [createActivityRouteEntry]. Своих данных у объявления нет. Всё нужное называют его типы.
 *
 * @param R маршрут
 * @param O тип результата
 * @param C контракт, который создаёт Dagger
 */
public class ResultActivityRouteDeclaration<
    R : ResultRoute<O>,
    O : NavigationResult,
    C : ActivityResultContract<R, O>,
    > internal constructor()
