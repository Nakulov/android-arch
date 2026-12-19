package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

private const val PAGE_TITLE = "Первая"
private const val PAGE_DEPTH = 3

class PageRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = PageRouter(navigator, logger)

    given(name = "открыта страница глубже") {
        `when` {
            router.onNavigation(PageNavigation.OpenPage(title = PAGE_TITLE, depth = PAGE_DEPTH))
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.Push(route = PageRoute(title = PAGE_TITLE, depth = PAGE_DEPTH)),
                )
            }
        }
    }

    given(name = "открыта заметка") {
        `when` {
            router.onNavigation(PageNavigation.OpenNote)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = NoteRoute))
            }
        }
    }
})
