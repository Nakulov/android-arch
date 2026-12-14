package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.screen.fixture.viewmodel.ContainerTestViewModel
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class RequireViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val store = ViewModelStore()
    val owner = mockk<ViewModelStoreOwner> {
        every { viewModelStore } returns store
    }

    given(name = "ViewModel создала оболочка — ключом по умолчанию, как StrataScreen") {
        val created = ContainerTestViewModel()
        ViewModelProvider.create(store, viewModelFactory { initializer { created } })
            .get(ContainerTestViewModel::class)
        shouldReturnTest(expected = created) {
            owner.requireViewModel<ContainerTestViewModel>()
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CREATED_MESSAGE) {
        owner.requireViewModel<ContainerTestViewModel>()
    }
})
