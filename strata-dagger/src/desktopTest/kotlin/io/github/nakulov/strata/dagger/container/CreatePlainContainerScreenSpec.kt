package io.github.nakulov.strata.dagger.container

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.fixture.SearchContainerView
import io.github.nakulov.strata.dagger.fixture.SearchRouter
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.dagger.screen.RouterFactory
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import javax.inject.Provider

@OptIn(StrataDaggerGeneratedApi::class)
class CreatePlainContainerScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val view = mockk<SearchContainerView>()
    val viewModel = mockk<SearchViewModel>()
    val router = mockk<SearchRouter>()
    val navigator = mockk<Navigator>()
    val logger = mockk<StrataScreenLogger>()
    val viewModels = mockk<Provider<SearchViewModel>> {
        every { get() } returns viewModel
    }
    val routers = mockk<RouterFactory<SearchRouter>> {
        every { create(navigator, logger) } returns router
    }
    val parts = ScreenParts(
        view,
        viewModels,
        routers,
    )
    val screen = createPlainContainerScreen(SearchViewModel::class, parts)

    shouldReturnTest(expected = view, options = TestOptions(name = "View — из частей")) {
        screen.view
    }
    shouldReturnTest(expected = viewModel, options = TestOptions(name = "ViewModel создаёт Dagger")) {
        screen.createViewModel()
    }
    shouldReturnTest(expected = router, options = TestOptions(name = "Router — с навигацией и логом контейнера")) {
        screen.createRouter(navigator, logger)
    }
})
