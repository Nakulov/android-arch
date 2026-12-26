package io.github.nakulov.strata.sample.dagger.checkout.review.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ReviewActions : ViewActions {

    fun goBack()

    fun order()
}
