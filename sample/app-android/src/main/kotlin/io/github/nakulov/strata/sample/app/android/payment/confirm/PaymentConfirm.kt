package io.github.nakulov.strata.sample.app.android.payment.confirm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val SCREEN_PADDING = 16
private const val CONFIRM_TITLE = "Подтвердите оплату на панели сверху"

// Экран в стеке Activity оплаты: кнопки — на панели PaymentView над ним.
@Composable
internal fun PaymentConfirm() {
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = CONFIRM_TITLE)
    }
}
