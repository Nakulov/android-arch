package io.github.nakulov.strata.sample.app.android.counter.main.view

import android.content.Context
import android.widget.Toast

private const val SAVED_PREFIX = "Счёт сейчас: "

internal class ToastSavedCountNotice(
    private val context: Context,
) : SavedCountNotice {

    override fun show(count: Int) {
        Toast.makeText(
            context,
            SAVED_PREFIX + count,
            Toast.LENGTH_SHORT,
        )
            .show()
    }
}
