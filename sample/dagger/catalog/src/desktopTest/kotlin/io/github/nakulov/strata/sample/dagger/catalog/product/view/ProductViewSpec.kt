package io.github.nakulov.strata.sample.dagger.catalog.product.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class ProductViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val actions = mockk<ProductActions>()
    val view = ProductView()

    given(name = "товар ещё не загружен") {
        val state = ProductViewState(quantity = 1, canDecrease = false)
        `when` {
            runComposeUiTest {
                setContent { view.Content(state, actions) }
                then {
                    onNodeWithText(BACK_TEXT).assertDoesNotExist()
                    onNodeWithText(ORDER_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
