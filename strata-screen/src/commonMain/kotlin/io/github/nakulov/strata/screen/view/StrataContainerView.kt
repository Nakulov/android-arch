package io.github.nakulov.strata.screen.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.ViewNews
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Базовый класс View контейнера: рисует оболочку вокруг вложенного экрана и показывает разовые события.
 *
 * ### Когда
 * У каждого экрана на `StrataContainerScreen` своя View. Для экрана без вложенных есть [StrataView].
 *
 * ### Как работает
 * Стеки, показанный стек и вложенный экран View берёт из [ContainerScope], остальное — из состояния. Стек меняют
 * ещё «назад» и ссылка, поэтому копия в состоянии отставала бы от показанного экрана.
 *
 * ### Пример
 * ```
 * class HomeView : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {
 *
 *     @Composable
 *     override fun Content(scope: ContainerScope, state: HomeViewState, actions: HomeActions) {
 *         Column {
 *             Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
 *             HomeTabs(
 *                 scope.stacks,
 *                 scope.activeStack,
 *                 tabConsumer = { tab -> actions.selectTab(tab) },
 *             )
 *         }
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 */
public abstract class StrataContainerView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {

    /**
     * Рисует оболочку. Вложенный экран появляется там, где вызван `scope.Content()`. В превью функцию не вызвать:
     * область создаёт только хост. Для превью панель выносят в отдельную функцию.
     *
     * @param scope стеки и вложенный экран; при каждой перерисовке новый, хранить его нельзя
     * @param state текущее состояние
     * @param actions что вызвать по действиям пользователя
     */
    @Composable
    public abstract fun Content(
        scope: ContainerScope,
        state: STATE,
        actions: ACTIONS,
    )

    /**
     * Показывает событие. Следующее ждёт, пока функция не завершится. Если событие пришло, пока экран скрыт, оно
     * показывается при возврате. Реализация по умолчанию ничего не делает.
     *
     * @param event событие одной из фич экрана
     */
    public open suspend fun onEvent(event: EVENT) {
        // Контейнеру без событий показывать нечего.
    }

    // internal: рисует только StrataContainerScreen, область контейнера вне хоста не создать.
    @Composable
    internal fun Render(
        scope: ContainerScope,
        viewState: StateFlow<STATE>,
        events: Flow<EVENT>,
        actions: ACTIONS,
    ) {
        val state by viewState.collectAsStateWithLifecycle()
        EventsEffect(events) { event -> onEvent(event) }
        Content(
            scope,
            state,
            actions,
        )
    }
}
