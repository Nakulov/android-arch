package user.home.main.view

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

// Android-тест модуля видит его internal-классы: иначе он не скомпилируется.
class HomeViewSpec : BehaviorSpec({
    shouldReturnTest(expected = "HomeView", options = TestOptions(name = "internal-класс модуля виден")) {
        HomeView::class.simpleName
    }
})
