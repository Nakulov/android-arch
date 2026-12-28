package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import io.github.nakulov.strata.navigation.Route

/**
 * Объявление маршрута, который открывает другую Activity и не ждёт от неё результата. Создаётся функцией
 * [createActivityRouteEntry].
 *
 * @param R маршрут
 * @property intentFunction по контексту и маршруту возвращает `Intent` этой Activity
 */
public class ActivityRouteDeclaration<R : Route> internal constructor(
    public val intentFunction: (Context, R) -> Intent,
)
