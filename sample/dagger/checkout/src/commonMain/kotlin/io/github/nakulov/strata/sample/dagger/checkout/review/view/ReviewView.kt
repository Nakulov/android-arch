package io.github.nakulov.strata.sample.dagger.checkout.review.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.checkout.main.view.createDeliveryTitle
import io.github.nakulov.strata.sample.dagger.checkout.review.view.model.ReviewViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val DELIVERY_PREFIX = "Доставка: "
private const val BACK = "Назад"
private const val ORDER = "Оформить"

internal class ReviewView
@Inject constructor() : StrataView<ReviewViewState, NoEvents, ReviewActions>() {

    @Composable
    override fun Content(state: ReviewViewState, actions: ReviewActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                Text(text = DELIVERY_PREFIX + createDeliveryTitle(state.delivery))
                Row {
                    TextButton(onClick = { actions.goBack() }) { Text(text = BACK) }
                    Button(onClick = { actions.order() }) { Text(text = ORDER) }
                }
            }
        }
    }
}
