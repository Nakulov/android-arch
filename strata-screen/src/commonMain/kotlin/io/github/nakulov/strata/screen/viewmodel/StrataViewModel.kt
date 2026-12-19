package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.log.StrataCoreLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.FeatureNews
import io.github.nakulov.strata.screen.news.NavigationNews
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.saving.FeatureStorage
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * Базовый класс ViewModel экрана: запускает фичи, собирает из них состояние View и разводит их News.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` своя ViewModel.
 *
 * ### Как работает
 * Фичи из [features] восстанавливаются после убийства процесса до первой отрисовки. При первом подключении экрана они
 * запускаются в `viewModelScope`, затем вызывается [onCreate]. [NavigationNews] уходят в Router, [ViewNews] — во View,
 * [FeatureNews] — в [onNews]. Дальше [onVisible] и [onHidden] вызываются при каждом показе и скрытии экрана.
 *
 * Фичи из [sharedFeatures] принадлежат контейнеру: экран читает их состояние и отправляет им Wish. Запускает и
 * сохраняет их, а также разводит их News ViewModel контейнера. Своя фича в этом списке не запустится.
 *
 * Методы жизненного цикла вызывает только хост экрана.
 *
 * ### Пример
 * ```
 * class SearchViewModel(
 *     private val search: SearchFeature,
 * ) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
 *     features = listOf(search),
 *     eventClass = SearchEvent::class,
 * ), SearchActions {
 *
 *     override val viewState: StateFlow<SearchViewState> = viewStateOf(search) { state ->
 *         SearchViewState(state.results)
 *     }
 *     override val actions: SearchActions get() = this
 *
 *     override fun search(query: String) {
 *         search.accept(SearchAction.Query(query))
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View; экран без событий — [io.github.nakulov.strata.screen.news.NoEvents]
 * @param ACTIONS действия экрана; экран без действий — [io.github.nakulov.strata.screen.view.NoActions]
 * @param ROUTER Router экрана
 * @param features все фичи экрана; библиотека запускает, сохраняет и слушает только их
 * @param sharedFeatures фичи контейнера, состояние которых читает экран; по умолчанию пусто — экран без общих фич
 * @param eventClass класс [EVENT]; событие другого типа — ошибка [IllegalStateException]
 */
// Подавление согласовано в плане: у базы ViewModel одна ответственность, функции — её жизненный цикл и состояние.
@Suppress("TooManyFunctions")
@OptIn(StrataScreenHostApi::class)
public abstract class StrataViewModel<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    >(
    private val features: List<Feature<*, *, *, out ScreenNews>>,
    private val sharedFeatures: List<FeatureHandle<*, *>> = emptyList(),
    private val eventClass: KClass<EVENT>,
) : ViewModel() {

    /**
     * Состояние View. Строится из состояний фич через `viewStateOf` и меняется вместе с ними.
     */
    public abstract val viewState: StateFlow<STATE>

    /**
     * Действия экрана. Их вызывает View, а Router передаёт в них результат закрытого экрана. Обычно ViewModel реализует
     * их сама и возвращает `this`.
     */
    public abstract val actions: ACTIONS

    /**
     * События View по порядку, каждое — один раз. Ждут в очереди, пока View их не прочитает.
     */
    @StrataScreenHostApi
    public val events: Flow<EVENT>

    private val eventQueue = Channel<EVENT>(Channel.UNLIMITED)

    private var router: ROUTER? = null
    private var isRestored = false
    private var isConnected = false
    private var isVisible = false
    private var hiddenReason = VisibilityReason.Navigation
    private lateinit var logger: StrataScreenLogger

    // events объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
    init {
        events = eventQueue.receiveAsFlow()
    }

    /**
     * Восстанавливает фичи после убийства процесса и дальше сохраняет их в [handle]. Вызывается до первой отрисовки,
     * чтобы View сразу получила восстановленное состояние. Повторный вызов, например после поворота, ничего не делает.
     *
     * @param handle хранилище, из которого восстанавливаются и в которое сохраняются фичи
     */
    @StrataScreenHostApi
    public fun restore(handle: SavedStateHandle) {
        if (isRestored) return
        isRestored = true
        val storage = FeatureStorage(handle)
        storage.restore(features)
        storage.register(features)
    }

    /**
     * Подключает экран. Первый вызов запускает фичи, затем вызывает [onCreate]. Повторный, например после поворота,
     * только заменяет Router.
     *
     * @param router Router, который теперь получает [NavigationNews]
     * @param logger лог экрана; действует лог первого подключения
     * @throws IllegalStateException если фичи ещё не восстановлены через [restore]
     */
    @StrataScreenHostApi
    public fun connect(router: ROUTER, logger: StrataScreenLogger) {
        check(isRestored) { "${this::class.simpleName}: connect до restore" }
        this.router = router
        if (isConnected) return
        isConnected = true
        this.logger = logger
        features.forEach { feature -> start(feature) }
        onCreate()
    }

    /**
     * Сообщает, что экран стал виден. Повторный вызов подряд ничего не делает.
     */
    @StrataScreenHostApi
    public fun dispatchVisible() {
        if (isVisible) return
        isVisible = true
        onVisible(hiddenReason)
    }

    /**
     * Сообщает, что экран скрылся. Ничего не делает, если экран и так скрыт.
     *
     * @param reason почему экран скрылся; с этой же причиной он потом станет виден
     */
    @StrataScreenHostApi
    public fun dispatchHidden(reason: VisibilityReason) {
        if (!isVisible) return
        isVisible = false
        hiddenReason = reason
        onHidden(reason)
    }

    internal fun <VS : ViewState> createViewState(source: StateSource<VS>): StateFlow<VS> {
        requireFeatures(source.features)
        return source.flow
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                source.getValue(),
            )
    }

    /**
     * Вызывается один раз за жизнь ViewModel, когда фичи уже запущены. Место для первой загрузки.
     */
    protected open fun onCreate() {
        // Экрану без одноразовой загрузки делать нечего.
    }

    /**
     * Вызывается каждый раз, когда экран стал виден. Место для обновления данных.
     *
     * @param reason почему экран был скрыт; при первом показе — [VisibilityReason.Navigation]. При
     * [VisibilityReason.ConfigurationChange] обновлять обычно нечего
     */
    protected open fun onVisible(reason: VisibilityReason) {
        // Экрану без обновления при показе делать нечего.
    }

    /**
     * Вызывается каждый раз, когда экран скрылся. Место, чтобы остановить нужное только видимому экрану. Экран под
     * диалогом не скрывается.
     *
     * @param reason почему экран скрылся
     */
    protected open fun onHidden(reason: VisibilityReason) {
        // Экрану без реакции на скрытие делать нечего.
    }

    /**
     * Получает [FeatureNews], которые не предназначены ни Router, ни View. Здесь одну фичу связывают с другой.
     * Реализация по умолчанию пишет предупреждение в лог.
     *
     * @param news [FeatureNews] одной из фич экрана
     */
    protected open fun onNews(news: FeatureNews) {
        logger.warn(message = "${this::class.simpleName}: News без получателя — $news")
    }

    private fun start(feature: Feature<*, *, *, out ScreenNews>) {
        feature.start(viewModelScope, StrataCoreLogger { message -> logger.warn(message) })
        feature.news
            .onEach { news -> deliver(news) }
            .launchIn(viewModelScope)
    }

    private fun deliver(news: ScreenNews) {
        when (news) {
            is NavigationNews -> dispatchNavigation(news)
            is ViewNews -> eventQueue.trySend(requireEvent(news))
            is FeatureNews -> onNews(news)
        }
    }

    private fun dispatchNavigation(news: NavigationNews) {
        val currentRouter = checkNotNull(router) { "${this::class.simpleName}: Router не подключён" }
        currentRouter.dispatch(news)
    }

    private fun requireEvent(news: ViewNews): EVENT {
        return checkNotNull(eventClass.safeCast(news)) {
            "${this::class.simpleName}: событие $news не типа ${eventClass.simpleName}"
        }
    }

    private fun requireFeatures(used: List<FeatureHandle<*, *>>) {
        val available = features + sharedFeatures
        val missing = used.filterNot { feature -> feature in available }
            .map { feature -> feature::class.simpleName }
        require(missing.isEmpty()) {
            "${this::class.simpleName}: фичи не в features и не в sharedFeatures — $missing"
        }
    }
}
