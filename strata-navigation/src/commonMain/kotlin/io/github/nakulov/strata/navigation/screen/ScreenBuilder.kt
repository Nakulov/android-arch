package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer
import kotlin.jvm.JvmName

/**
 * Описывает экран: какой маршрут его открывает и что он рисует.
 *
 * ### Когда
 * Подходит большинству экранов. Если фабрике нужны зависимости из DI, наследуют [ScreenFactory].
 *
 * ### Пример
 * ```
 * screen<FoundItemRoute> { route -> FoundItemScreen(route.id) }
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
 * @param contentConsumer рисует экран по его маршруту
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R) -> Unit,
): ScreenFactory<R> {
    return screen<R>(presentation, transitions) { route, _ -> contentConsumer(route) }
}

/**
 * Описывает экран внутри контейнера, которому нужна ViewModel контейнера.
 *
 * ### Когда
 * Шаги мастера работают с общими данными: их держит ViewModel контейнера, шаг её только достаёт.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
 * @param contentConsumer рисует экран; получает маршрут и хранилище ViewModel ближайшего контейнера. Если экран не в
 * контейнере, обращение к хранилищу — ошибка [IllegalStateException]
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
): ScreenFactory<R> {
    return LambdaScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        presentation = presentation,
        resultType = null,
        transitions = transitions,
        contentConsumer = contentConsumer,
    )
}

// JvmName: сигнатура на JVM та же, что у screen<R>, — тип результата лишь параметр типа.

/**
 * Описывает экран, который возвращает результат при закрытии.
 *
 * ### Когда
 * Экран закрывается командой `Pop(result = …)`. Если описать его как `screen<R>`, результат не объявлен и такая команда
 * упадёт с [IllegalStateException].
 *
 * ### Пример
 * ```
 * screen<FilterRoute, FilterResult>(presentation = DialogPresentation()) { _ -> FilterScreen() }
 * ```
 *
 * @param R маршрут экрана; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
 * @param contentConsumer рисует экран по его маршруту
 * @return фабрика для [Screens]
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R) -> Unit,
): ScreenFactory<R> {
    return screen<R, O>(presentation, transitions) { route, _ -> contentConsumer(route) }
}

// JvmName — как у перегрузки выше.

/**
 * Описывает экран внутри контейнера, который возвращает результат и которому нужна ViewModel контейнера.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute, CategoryResult> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param R маршрут экрана; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
 * @param contentConsumer рисует экран; получает маршрут и хранилище ViewModel ближайшего контейнера. Если экран не в
 * контейнере, обращение к хранилищу — ошибка [IllegalStateException]
 * @return фабрика для [Screens]
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
): ScreenFactory<R> {
    return LambdaScreenFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        presentation = presentation,
        resultType = ResultType.of<O>(),
        transitions = transitions,
        contentConsumer = contentConsumer,
    )
}
