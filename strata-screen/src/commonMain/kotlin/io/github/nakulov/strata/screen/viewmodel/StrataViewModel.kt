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
 * База ViewModel экрана: фичи из [features] восстанавливает, запускает и сохраняет библиотека, их News разводит
 * сама — [NavigationNews] в Router экрана, [ViewNews] во View, [FeatureNews] — в [onNews]. При первом подключении к
 * экрану — восстановление фич, запуск в `viewModelScope`, [onCreate]; дальше — [onVisible] и [onHidden] при
 * каждом показе и скрытии экрана. [sharedFeatures] — только фичи, которыми владеет контейнер: экран читает их
 * состояние и отправляет им Wish, а запускает, сохраняет их и разводит их News ViewModel контейнера; своя фича в
 * этом списке не запустится. [eventClass] — тип событий View: `SearchEvent::class`, без событий —
 * `NoEvents::class`. Действия экрана — [actions]. Методы жизненного цикла вызывает только хост экрана.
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

    /** Состояние View — всегда своё, из состояний фич: `viewStateOf(feature) { state -> mapper.map(state) }`. */
    public abstract val viewState: StateFlow<STATE>

    /**
     * Действия экрана: View вызывает их, Router передаёт в них результат экрана сверху. Обычно ViewModel
     * реализует [ACTIONS] сама — `override val actions: SearchActions get() = this`; экран без действий —
     * `override val actions: NoActions = NoActions`.
     */
    public abstract val actions: ACTIONS

    /** События View по одному разу, по порядку; ждут, пока View их не прочитает. */
    @StrataScreenHostApi
    public val events: Flow<EVENT>

    private val eventQueue = Channel<EVENT>(Channel.UNLIMITED)

    private var router: ROUTER? = null
    private var isConnected = false
    private var isVisible = false
    private var hiddenReason = VisibilityReason.Navigation
    private lateinit var logger: StrataScreenLogger

    // events объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
    init {
        events = eventQueue.receiveAsFlow()
    }

    /**
     * Подключение экрана: Router — при каждом (после поворота экран создаёт новый), хранилище и лог — при первом:
     * восстановление фич, запуск с логом экрана, [onCreate].
     */
    @StrataScreenHostApi
    public fun connect(
        handle: SavedStateHandle,
        router: ROUTER,
        logger: StrataScreenLogger,
    ) {
        this.router = router
        if (isConnected) return
        isConnected = true
        this.logger = logger
        val storage = FeatureStorage(handle)
        storage.restore(features)
        features.forEach { feature -> start(feature) }
        storage.register(features)
        onCreate()
    }

    /** Экран стал виден; причина — та, с которой он скрылся; первый показ — [VisibilityReason.Navigation]. */
    @StrataScreenHostApi
    public fun dispatchVisible() {
        if (isVisible) return
        isVisible = true
        onVisible(hiddenReason)
    }

    /** Экран скрылся по [reason]. */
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

    /** Один раз за жизнь ViewModel, после запуска фич: одноразовая загрузка. */
    protected open fun onCreate() {
        // Экрану без одноразовой загрузки делать нечего.
    }

    /** Экран стал виден: обновление данных; при [VisibilityReason.ConfigurationChange] обычно ничего. */
    protected open fun onVisible(reason: VisibilityReason) {
        // Экрану без обновления при показе делать нечего.
    }

    /** Экран скрылся: остановка того, что нужно только видимому экрану. */
    protected open fun onHidden(reason: VisibilityReason) {
        // Экрану без реакции на скрытие делать нечего.
    }

    /** News для ViewModel: связь между фичами — `stats.accept(…)`. По умолчанию — предупреждение в лог экрана. */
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
