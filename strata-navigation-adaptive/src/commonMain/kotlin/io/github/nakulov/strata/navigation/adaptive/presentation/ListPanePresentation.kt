package io.github.nakulov.strata.navigation.adaptive.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

/**
 * Помечает экран как список: на широком окне он стоит слева, а справа — открытая деталь.
 *
 * ### Как работает
 * Деталь — экран с [DetailPanePresentation] над списком в том же стеке. Рядом экраны ставит
 * `rememberListDetailStrategy`. Без неё и на узком окне список занимает всё окно.
 *
 * ### Пример
 * ```
 * screen<SearchRoute>(presentation = ListPanePresentation { NothingSelected() }) { _ -> SearchScreen() }
 * ```
 *
 * @property placeholderAction рисует правую часть, пока деталь не открыта. Это только картинка: ViewModel и команд
 * навигации у неё нет
 */
public class ListPanePresentation(
    internal val placeholderAction: @Composable () -> Unit,
) : Presentation {

    // По ключу стратегия узнаёт список и берёт его заглушку.
    override val metadata: Map<String, Any>
        get() = metadata { put(ListPaneKey, this@ListPanePresentation) }
}
