package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route

/**
 * Объявляет маршрут, который открывает другую Activity и не ждёт от неё результата.
 *
 * ### Когда
 * Экран открывает, например, настройки поиска в отдельной Activity. Нужен её ответ — есть вариант с контрактом.
 *
 * ### Как работает
 * Закрытая Activity возвращает к открывшему экрану, `onResult` его Router не вызывается.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchSettingsEntry = createActivityRouteEntry<SearchSettingsRoute>(
 *     intentFunction = { context, _ -> Intent(context, SearchSettingsActivity::class.java) },
 * )
 * ```
 *
 * @param R маршрут, класс с `@Serializable`
 * @param intentFunction по контексту и маршруту возвращает `Intent` этой Activity
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route> createActivityRouteEntry(intentFunction: (Context, R) -> Intent): ActivityRouteDeclaration<R> {
    return ActivityRouteDeclaration(intentFunction)
}

/**
 * Объявляет маршрут, который открывает другую Activity и возвращает её результат.
 *
 * ### Когда
 * Экран ждёт ответа другой Activity, например сканера штрихкода для поиска. Ответ приходит в `onResult` его Router.
 *
 * ### Как работает
 * Контракт [C] создаёт Dagger, поэтому у него могут быть зависимости. Объекты из `modules` в [ScreenEntry] видит только
 * он. Контракт один на стек, данные одного открытия в нём не хранят.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val scanBarcodeEntry = createActivityRouteEntry<ScanBarcodeRoute, BarcodeResult, ScanBarcodeContract>()
 * ```
 *
 * @param R маршрут, класс с `@Serializable`; он же объявляет тип результата
 * @param O тип результата
 * @param C контракт Activity Result API, класс с `@Inject`
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : ResultRoute<O>,
    O : NavigationResult,
    C : ActivityResultContract<R, O>,
    > createActivityRouteEntry(): ResultActivityRouteDeclaration<R, O, C> {
    return ResultActivityRouteDeclaration()
}
