package io.github.nakulov.strata.screen.host

import android.app.Activity
import android.content.Intent

/**
 * Закрытие Activity из её Router: [close] без данных — отмена (`RESULT_CANCELED`), с данными — результат
 * (`RESULT_OK`). Формат данных — контракт приложения (`ActivityResultContract`), Strata его не задаёт.
 * `StrataActivity` создаёт closer заново в каждом `onCreate` и передаёт в `createRouter`: после поворота Router и
 * closer — новые, со ссылкой на новую Activity.
 */
public class ActivityCloser internal constructor(
    private val activity: Activity,
) {

    /** Отмена: открывшая Activity получает `RESULT_CANCELED`. */
    public fun close() {
        activity.setResult(Activity.RESULT_CANCELED)
        activity.finish()
    }

    /** Результат [resultIntent]: открывшая Activity получает `RESULT_OK` и данные. */
    public fun close(resultIntent: Intent) {
        activity.setResult(Activity.RESULT_OK, resultIntent)
        activity.finish()
    }
}
