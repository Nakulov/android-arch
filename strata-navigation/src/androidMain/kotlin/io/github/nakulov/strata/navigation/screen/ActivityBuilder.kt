package io.github.nakulov.strata.navigation.screen

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer

/**
 * Описывает чужую Activity как экран. Маршрут открывает эту Activity, а её ответ возвращается результатом.
 *
 * ### Когда
 * Экран ждёт ответа другой Activity, например сканера штрихкода для поиска или выбора файла. Router открывает её
 * командой `Push` и получает ответ в `onResult`, как результат экрана.
 *
 * ### Как работает
 * Запись в стеке ничего не рисует, под ней виден открывший экран. Activity запускается один раз. Поворот и убийство
 * процесса запуск не повторяют. Ответ закрывает только эту запись, экраны над ней остаются. Отмену контракт тоже
 * возвращает результатом. Такую запись кладут только `Push` и `OnTop`. Если Activity не найдена, запуск падает с
 * `ActivityNotFoundException`. Ожидаемый отказ контракт возвращает из `getSynchronousResult`.
 *
 * ### Пример
 * ```
 * activity<ScanBarcodeRoute, BarcodeResult>(ScanBarcodeContract())
 * ```
 *
 * @param R маршрут; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте и контракте, иначе код не скомпилируется
 * @param contract контракт Activity Result API: маршрут — вход, результат — ответ Activity, в том числе отмена
 * @return фабрика для [Screens]
 */
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> activity(
    contract: ActivityResultContract<R, O>,
): ScreenFactory<R> {
    return ActivityScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = ResultType.of<O>(),
        contract = contract,
    )
}

/**
 * Описывает чужую Activity без результата как экран. Маршрут открывает эту Activity, а её закрытие возвращает к
 * открывшему экрану.
 *
 * ### Когда
 * От другой Activity не ждут ответа, например от настроек поиска. Нужен ответ — есть `activity` с контрактом.
 *
 * ### Как работает
 * Запись в стеке ничего не рисует, под ней виден открывший экран. Activity запускается один раз. Поворот и убийство
 * процесса запуск не повторяют. Закрытая Activity снимает только эту запись, `onResult` не вызывается. Такую запись
 * кладут только `Push` и `OnTop`. Если Activity не найдена, запуск падает с `ActivityNotFoundException`.
 *
 * ### Пример
 * ```
 * activity<SearchSettingsRoute> { context, route ->
 *     Intent(context, SearchSettingsActivity::class.java).putExtra(EXTRA_SECTION, route.section)
 * }
 * ```
 *
 * @param R маршрут
 * @param intentFunction по контексту и маршруту возвращает `Intent` этой Activity
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> activity(noinline intentFunction: (Context, R) -> Intent): ScreenFactory<R> {
    return PlainActivityScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        intentFunction = intentFunction,
    )
}
