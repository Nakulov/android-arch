package user.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

// Тест приложения видит его internal-классы: иначе он не скомпилируется.
class AppInternalsSpec : BehaviorSpec({
    shouldReturnTest(expected = "AppComponent", options = TestOptions(name = "internal-класс приложения виден")) {
        AppComponent::class.simpleName
    }
})
