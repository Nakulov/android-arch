package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.windows.WindowsRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class OpenWindowsSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val openWindows = OpenWindows()

    given(name = "два окна с одним стартом") {
        `when` {
            openWindows.open(WindowsRoute.Page(number = 1))
            openWindows.open(WindowsRoute.Page(number = 1))
            then {
                openWindows.windows shouldBe makeTwoWindows()
            }
        }
    }

    given(name = "первое из двух окон закрыто") {
        `when` {
            openWindows.open(WindowsRoute.Page(number = 1))
            openWindows.open(WindowsRoute.Page(number = 1))
            openWindows.close(FIRST_WINDOW_ID)
            then {
                openWindows.windows shouldBe makeSecondWindowOnly()
            }
        }
    }

    given(name = "окно открыто после закрытия первого") {
        `when` {
            openWindows.open(WindowsRoute.Page(number = 1))
            openWindows.open(WindowsRoute.Page(number = 1))
            openWindows.close(FIRST_WINDOW_ID)
            openWindows.open(WindowsRoute.Page(number = 1))
            then {
                openWindows.windows shouldBe makeSecondAndThirdWindows()
            }
        }
    }
})
