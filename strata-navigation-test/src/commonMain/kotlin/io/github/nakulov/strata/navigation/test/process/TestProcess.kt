package io.github.nakulov.strata.navigation.test.process

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private const val RESTART_IN_PROGRESS = "TestProcess ещё перезапускается: дождись кадра через waitForIdle()"

/**
 * Процесс приложения в UI-тесте: его можно «убить» и запустить снова с тем, что успело сохраниться.
 *
 * ### Когда
 * Тест проверяет, что экран переживает убийство процесса системой.
 *
 * ### Как работает
 * Процесс даёт содержимому своё хранилище ViewModel, `SavedStateRegistry` и `rememberSaveable`. После [restart]
 * содержимое на один кадр пропадает и создаётся заново. Новый процесс получает только сохранённое, а ViewModel и
 * значения `remember` создаются с нуля. Стек навигации восстанавливает держатель из `rememberNavigationHolder`,
 * если он создан внутри [Content].
 *
 * ### Пример
 * ```
 * val process = TestProcess()
 * runComposeUiTest {
 *     setContent { process.Content { StrataNavHost(rememberNavigationHolder(screens, start = SearchRoute)) } }
 *     onNodeWithText(text = "Найти").performClick()
 *     runOnIdle { process.restart() }
 *     waitForIdle()
 *     onNodeWithText(text = "Найдено: 3").assertExists()
 * }
 * ```
 */
public class TestProcess {

    private var window by mutableStateOf<ProcessWindow?>(ProcessWindow())
    private var restoredWindow: ProcessWindow? = null

    /**
     * Показывает содержимое процесса. Вызывается один раз, в корне `setContent`.
     *
     * ### Пример
     * ```
     * setContent { process.Content { SearchScreen() } }
     * ```
     *
     * @param contentAction содержимое окна приложения
     */
    @Composable
    public fun Content(contentAction: @Composable () -> Unit) {
        val shownWindow = window
        if (shownWindow == null) {
            // Пустой кадр между процессами: без него Compose оставил бы состояние прежнего. key() не подходит —
            // меняет ключи rememberSaveable, и сохранённое не находится.
            SideEffect { window = restoredWindow }
        } else {
            shownWindow.Content(contentAction)
        }
    }

    /**
     * Убивает процесс и запускает новый с сохранённым состоянием. Вызывается в `runOnIdle`, новое содержимое
     * появляется после `waitForIdle()`.
     *
     * @throws IllegalStateException если прошлый перезапуск ещё не показал содержимое
     */
    public fun restart() {
        val killedWindow = checkNotNull(window) { RESTART_IN_PROGRESS }
        restoredWindow = killedWindow.recreate()
        window = null
    }
}
