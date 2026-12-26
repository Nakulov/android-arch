package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute

// В граф приложения контракт попадает сам, а получает его модуль, который открывает оформление.
@ContractEntry
internal fun createCheckoutContract(): CheckoutContract {
    return CheckoutContract { input -> CheckoutRoute(productId = input.productId, quantity = input.quantity) }
}
