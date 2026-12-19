package io.github.nakulov.strata.screen.host

import android.app.Activity
import android.content.Intent

/**
 * Закрывает Activity из её Router.
 *
 * ### Когда
 * Activity открыли ради результата, например оплаты. Объект приходит в `StrataActivity.createRouter`.
 *
 * ### Как работает
 * После поворота Activity новая, и Router вместе с этим объектом создаётся заново.
 */
public class ActivityCloser internal constructor(
    private val activity: Activity,
) {

    /**
     * Закрывает Activity без результата. Открывшая Activity получает `RESULT_CANCELED`.
     */
    public fun close() {
        activity.setResult(Activity.RESULT_CANCELED)
        activity.finish()
    }

    /**
     * Закрывает Activity с результатом. Открывшая Activity получает `RESULT_OK`.
     *
     * @param resultIntent данные результата; их формат задаёт приложение, обычно в `ActivityResultContract`
     */
    public fun close(resultIntent: Intent) {
        activity.setResult(Activity.RESULT_OK, resultIntent)
        activity.finish()
    }
}
