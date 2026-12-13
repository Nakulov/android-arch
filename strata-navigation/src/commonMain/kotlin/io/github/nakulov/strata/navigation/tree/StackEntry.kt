package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Запись стека: [id] — ключ её ViewModel и сохранённого состояния, [route] — экран с аргументами; у записи-контейнера
 * — [container] со стеками вкладок; [result] — результат экрана, снятого над записью, пока экран его не забрал.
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
)
