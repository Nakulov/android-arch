package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class OpenWindowsSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val openWindows = OpenWindows()

    shouldReturnTest(expected = makeShopWindow(), options = TestOptions(name = "сначала открыт магазин")) {
        openWindows.windows
    }

    given(name = "открыты второе окно магазина и касса") {
        `when` {
            openWindows.open(WindowKind.SHOP)
            openWindows.open(WindowKind.PAYMENT)
            then {
                openWindows.windows shouldBe makeThreeWindows()
            }
        }
    }

    // Номер закрытого окна не повторяется: новое окно не получит чужой стек.
    given(name = "касса закрыта и открыта снова") {
        `when` {
            openWindows.open(WindowKind.PAYMENT)
            openWindows.close(id = 1)
            openWindows.open(WindowKind.PAYMENT)
            then {
                openWindows.windows shouldBe makeReopenedPayment()
            }
        }
    }
})
