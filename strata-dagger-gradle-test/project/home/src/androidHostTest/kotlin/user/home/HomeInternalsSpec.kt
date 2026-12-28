package user.home

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import user.home.main.view.HomeView

// Android-тест модуля видит его internal-классы: иначе он не скомпилируется.
class HomeInternalsSpec : BehaviorSpec({
    shouldReturnTest(expected = "HomeView", options = TestOptions(name = "internal-класс модуля виден")) {
        HomeView::class.simpleName
    }
})
