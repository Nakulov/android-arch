package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class ItemListRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<ItemListActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = ItemListRouter(navigator, logger)

    given(name = "открыт элемент") {
        `when` {
            router.onNavigation(ItemListNavigation.OpenItem(id = 2))
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnSelf(
                        command = NavigationCommand.Push(
                            route = ItemDetailRoute(id = 2),
                            ifExists = IfExists.PopTo,
                        ),
                    ),
                )
            }
        }
    }

    given(name = "открыт фильтр") {
        `when` {
            router.onNavigation(ItemListNavigation.OpenFilter)
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute)),
                )
            }
        }
    }

    given(name = "фильтр выбран") {
        `when` {
            router.onResult(FilterResult(filter = ItemFilter.Even), actions)
            then {
                verifySequence { actions.applyFilter(ItemFilter.Even) }
                confirmVerified(logger)
            }
        }
    }

    // Текст предупреждения — поведение базового Router, его проверяет спека strata-screen.
    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(mockk<NavigationResult>(), actions)
            then {
                verifySequence { logger.warn(any()) }
                confirmVerified(actions)
            }
        }
    }
})
