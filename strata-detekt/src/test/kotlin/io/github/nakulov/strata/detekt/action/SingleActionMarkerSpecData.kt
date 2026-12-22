package io.github.nakulov.strata.detekt.action

const val TWO_MARKERS_TEXT =
    "Действие помечено и Wish, и Internal: оставь один маркер — Wish, если действие приходит снаружи, " +
        "Internal, если фича отправляет его себе сама."
const val NO_MARKER_TEXT =
    "Действие без маркера нельзя отправить: добавь Wish, если действие приходит снаружи, " +
        "или Internal, если фича отправляет его себе сама."

const val TWO_MARKERS_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action {

    data object Sync : SearchAction, Wish, Internal
}
"""

const val NO_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action

sealed interface SearchAction : Action {

    data class Query(val text: String) : SearchAction
}
"""

const val INHERITED_SECOND_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action

sealed interface SearchWish : SearchAction, Wish

data object Sync : SearchWish, Internal
"""

const val ONE_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action {

    data class Query(val text: String) : SearchAction, Wish

    data object Retry : SearchAction, Internal
}
"""

const val INHERITED_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action

sealed interface SearchWish : SearchAction, Wish

data object Clear : SearchWish
"""

const val NOT_CONCRETE_CODE = """
import io.github.nakulov.strata.core.action.Action

interface SearchAction : Action

sealed class FilterAction : SearchAction

abstract class SortAction : SearchAction
"""

const val NOT_ACTION_CODE = """
data object Sync
"""

const val SUPPRESSED_MARKERS_CODE = """
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

@Suppress("SingleActionMarker")
data object Sync : Wish, Internal
"""

const val UNRESOLVED_PARENT_CODE = """
data object Sync : MissingAction
"""

fun makeTwoMarkersFindings(): List<String> {
    return listOf(element = "8:17 $TWO_MARKERS_TEXT")
}

fun makeNoMarkerFindings(): List<String> {
    return listOf(element = "6:16 $NO_MARKER_TEXT")
}

fun makeInheritedSecondMarkerFindings(): List<String> {
    return listOf(element = "10:13 $TWO_MARKERS_TEXT")
}
