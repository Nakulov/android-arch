package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute

// Содержимое окна кассы. У каждой кассы свой стек, а с ним и свой сеанс оплаты.
@Composable
internal fun PaymentApp(component: AppComponent) {
    val stack = rememberStack(component.getPaymentStack())
    StrataNavHost(rememberNavigationHolder(stack.screens, UnpaidRoute))
}
