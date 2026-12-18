package io.github.nakulov.strata.screen.host

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.navigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.log.createPlatformLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * База Activity: в `onCreate` создаёт держатель навигации [screens] со стартом [startRoute], ViewModel в хранилище
 * Activity, подключает к ней хранилище состояния, Router и лог [screenLogger], сообщает ей о видимости Activity и
 * рисует View. Связка — до первой композиции: News работают с первого `onCreate`. View рисует стек сама —
 * `StrataNavHost(holder)` внутри `Content`; Router командует корнем — `holder.execute(NewStack(…))`.
 * [viewModelClass] — ключ ViewModel в хранилище Activity: `SessionViewModel::class`.
 */
public abstract class StrataActivity<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    private val viewModelClass: KClass<VM>,
) : ComponentActivity() {

    /**
     * Лог Activity: ViewModel и Router Activity, экраны стека — через `LocalStrataScreenLogger`. По умолчанию — лог
     * платформы.
     */
    protected open val screenLogger: StrataScreenLogger = createPlatformLogger()

    /** Экраны стека Activity. */
    protected abstract val screens: Screens

    /** Первый маршрут стека; после убийства процесса берётся сохранённое дерево. */
    protected abstract val startRoute: Route

    /** Действия ViewModel Activity — для колбэков вне View (результат лаунчера); доступны после `onCreate`. */
    protected val actions: ACTIONS
        get() = viewModel.actions

    private lateinit var viewModel: VM

    /** ViewModel Activity с фичами; вызывается один раз за жизнь ViewModel — поворот её не пересоздаёт. */
    protected abstract fun createViewModel(): VM

    /** Router с держателем, закрытием Activity и логом; создаётся заново в каждом `onCreate` — после поворота тоже. */
    protected abstract fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER

    /** View Activity; стек рисует сама — `StrataNavHost(holder)` внутри `Content`. */
    protected abstract fun createView(holder: NavigationHolder): StrataView<STATE, EVENT, ACTIONS>

    // Закрыт: свой setContent без связки дал бы пустой экран без падения; настройка наследника — onActivityCreated.
    final override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val holder = navigationHolder(
            this,
            screens,
            startRoute,
        )
        viewModel = createActivityViewModel()
        val router = createRouter(
            holder,
            ActivityCloser(this),
            screenLogger,
        )
        val view = createView(holder)
        ActivityConnection(ComponentActivityPort(this)).connect(
            viewModel = viewModel,
            router = router,
            logger = screenLogger,
            createdAction = {
                showContent(view)
                onActivityCreated(savedInstanceState)
            },
        )
    }

    /** Настройка наследника после связки и `setContent`: `enableEdgeToEdge()`, подписки окна. */
    protected open fun onActivityCreated(savedInstanceState: Bundle?) {
        // Activity без своей настройки делать нечего.
    }

    private fun createActivityViewModel(): VM {
        val factory = viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
        return ViewModelProvider.create(this, factory)
            .get(viewModelClass)
    }

    @OptIn(StrataScreenHostApi::class)
    private fun showContent(view: StrataView<STATE, EVENT, ACTIONS>) {
        setContent {
            CompositionLocalProvider(LocalStrataScreenLogger provides screenLogger) {
                view.Render(
                    viewState = viewModel.viewState,
                    events = viewModel.events,
                    actions = viewModel.actions,
                )
            }
        }
    }
}
