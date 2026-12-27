package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.stack.Stack
import io.github.nakulov.strata.dagger.stack.StackModules
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentGatewayModule

/** Стек кассы: свои экраны и один сеанс оплаты на окно. */
@StackModules(PaymentGatewayModule::class)
interface PaymentStack : Stack
