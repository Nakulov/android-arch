package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import io.mockk.every
import io.mockk.mockk

const val ACTIVITY_PARAMS = "данные Activity"
const val ACTIVITY_VIEW_MODEL = "ViewModel Activity"
const val ACTIVITY_PART = "Activity"
const val STACK_PART = "стек"

fun makeOwner(): ViewModelStoreOwner {
    val store = ViewModelStore()
    return mockk<ViewModelStoreOwner> {
        every { viewModelStore } returns store
    }
}
