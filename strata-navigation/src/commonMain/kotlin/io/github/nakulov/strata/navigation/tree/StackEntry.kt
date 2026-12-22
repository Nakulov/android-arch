package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Запись стека: один открытый экран.
 *
 * @property id ключ записи: по нему живут её ViewModel и сохранённое состояние. У двух записей с равным маршрутом id
 * разные
 * @property route маршрут экрана с аргументами
 * @property container вкладки экрана-контейнера; `null` — обычный экран
 * @property result результат закрытого экрана, который этот экран ещё не забрал; `null` — результата нет
 * @property openerId id записи, которая открыла эту командой `OnTop` и получит её результат. `strata.host` — экран
 * открыт командой `Push` держателя, результат получит владелец держателя (Activity или окно). `null` — экран открыт
 * обычной командой экрана
 */
@Serializable
public data class StackEntry(
    @SerialName("id")
    public val id: String,
    @SerialName("route")
    public val route: Route,
    @SerialName("container")
    public val container: EntryContainer? = null,
    @SerialName("result")
    public val result: NavigationResult? = null,
    @SerialName("opener_id")
    public val openerId: String? = null,
)
