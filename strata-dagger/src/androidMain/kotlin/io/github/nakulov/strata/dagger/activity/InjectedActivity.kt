package io.github.nakulov.strata.dagger.activity

import android.content.Intent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс Activity, части которой создаёт Dagger: ViewModel, Router и View с `@Inject`.
 *
 * ### Когда
 * Экраны приложения собраны через `strata-dagger-ksp`. Без Dagger наследуют [StrataActivity].
 *
 * ### Как работает
 * На наследнике стоит [ActivityEntry], а `Application` приложения реализует [InjectedApplication]. Руками остаются
 * только [startRoute] и, если Activity нужны данные из `Intent`, [createParams].
 *
 * ViewModel, её фичи и общие объекты стека живут до закрытия Activity. Router и View новые в каждом `onCreate`, в том
 * числе после поворота. Только Router может получить через `@Inject` навигацию и [ActivityCloser], только View —
 * [StackSlot]: у ViewModel они удержали бы старую Activity после поворота.
 *
 * Сама Activity получает объекты из графа полями с `@Inject`: её создаёт Android, а не Dagger. Поля, в том числе
 * базовых классов, заполняются в каждом `onCreate` до [startRoute]. Поэтому [startRoute], которому нужно поле, пишут
 * через `get()` или `by lazy`: обычный `val` вычисляется раньше, и приложение упадёт.
 *
 * Наследовать можно через свои базовые классы. [ActivityEntry] нужен только последнему наследнику.
 *
 * ### Пример
 * ```
 * @ActivityEntry
 * class SearchActivity :
 *     InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
 *         SearchViewModel::class,
 *     ) {
 *
 *     override val startRoute: Route
 *         get() = search.createRoute()
 *
 *     @Inject
 *     lateinit var search: SearchContract
 *
 *     override fun createParams(intent: Intent): SearchParams = SearchParams(query = intent.dataString.orEmpty())
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия Activity
 * @param ROUTER Router Activity
 * @param V View Activity
 * @param VM ViewModel Activity
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
@OptIn(StrataDaggerGeneratedApi::class)
public abstract class InjectedActivity<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    V : StrataView<STATE, EVENT, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
) : StrataActivity<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

    final override val screens: Screens
        get() = retained.screens

    // Не раньше onCreate: в конструкторе у Activity ещё нет ни Application, ни Intent. Типы сверил процессор: компонент
    // создан по типам этого же класса. onCreate читает screens раньше startRoute, поэтому поля к нему уже заполнены.
    @Suppress("UNCHECKED_CAST")
    private val retained by lazy {
        val factories = getActivityFactories(application)
        val parts = factories.getOrCreate(activityClass = javaClass, owner = this) { createParams(intent) }
        val typedParts = parts as RetainedActivity<V, VM, ROUTER, InjectedActivity<*, *, *, *, *, *>>
        typedParts.inject(this)
        typedParts
    }

    final override fun createViewModel(): VM {
        return retained.createViewModel()
    }

    final override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER {
        return retained.createRouter(
            holder,
            closer,
            logger,
        )
    }

    final override fun createView(stack: StackSlot): V {
        return retained.createView(stack)
    }

    /**
     * Читает данные Activity из [intent]. Их получают через `@Inject` ViewModel, фичи, Router и View.
     *
     * ### Как работает
     * Вызывается один раз, до создания ViewModel. Поворот вызов не повторяет, а после убийства процесса он приходит
     * снова с тем же `Intent`. Новый `Intent` из `onNewIntent` сюда не попадает: его передают через `actions`.
     *
     * Поля Activity с `@Inject` здесь ещё пустые: они заполняются из графа, которому нужны эти данные.
     *
     * Наследник называет точный тип результата: по нему Dagger находит данные. Саму Activity в данные не кладут: после
     * поворота она осталась бы в памяти.
     *
     * @param intent с чем открыта Activity
     * @return данные Activity; по умолчанию их нет
     */
    protected open fun createParams(intent: Intent): Any {
        return Unit
    }
}
