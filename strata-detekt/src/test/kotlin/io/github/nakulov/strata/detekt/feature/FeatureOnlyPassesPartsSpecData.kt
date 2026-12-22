package io.github.nakulov.strata.detekt.feature

const val FEATURE_TEXT =
    "Наследник Feature только передаёт части в конструктор базы: убери тело и val/var конструктора, " +
        "логику перенеси в Actor, Reducer или процессор."

const val NOT_FEATURE_CODE = """
open class Screen

class SearchScreen(val title: String) : Screen() {

    fun load() = Unit
}
"""

const val UNRESOLVED_PARENT_CODE = """
class SearchFeature : MissingFeature() {

    fun load() = Unit
}
"""

// Части фичи — общие для всех примеров: проверяемый класс всегда начинается со строки 11.
private const val PARTS_CODE = """
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.news.News

interface SearchAction : Action

class SearchActor : Actor<SearchAction, Int, String>()

"""

private const val PARENT_CODE =
    "Feature<SearchAction, Int, String, News>(initialState = 0, actor = SearchActor(), reducer = { state, _ -> state })"

fun makeFeatureCode(body: String): String {
    return "${PARTS_CODE}class SearchFeature : $PARENT_CODE {\n    $body\n}\n"
}

fun makeConstructorCode(parameter: String): String {
    return "${PARTS_CODE}class SearchFeature($parameter) : Feature<SearchAction, Int, String, News>(\n" +
        "    initialState = 0,\n    actor = actor,\n    reducer = { state, _ -> state },\n)\n"
}

fun makeAnonymousCode(): String {
    return "${PARTS_CODE}val feature = object : $PARENT_CODE {\n    val limit: Int = 1\n}\n"
}

fun makeIndirectCode(): String {
    return "${PARTS_CODE}abstract class BaseFeature : $PARENT_CODE\n\n" +
        "class SearchFeature : BaseFeature() {\n    fun load() = Unit\n}\n"
}

fun makeAbstractCode(): String {
    return "${PARTS_CODE}abstract class BaseFeature : $PARENT_CODE {\n    fun load() = Unit\n}\n"
}

fun makeNeighborFunctionCode(): String {
    return "${PARTS_CODE}class SearchFeature : $PARENT_CODE\n\nprivate fun load() = Unit\n"
}

fun makeSuppressedCode(): String {
    return "$PARTS_CODE@Suppress(\"FeatureOnlyPassesParts\")\n" +
        "class SearchFeature : $PARENT_CODE {\n    fun load() = Unit\n}\n"
}

fun makeClassFindings(): List<String> {
    return listOf(element = "11:7 $FEATURE_TEXT")
}

fun makeAbstractFindings(): List<String> {
    return listOf(element = "11:16 $FEATURE_TEXT")
}

fun makeAnonymousFindings(): List<String> {
    return listOf(element = "11:15 $FEATURE_TEXT")
}

fun makeIndirectFindings(): List<String> {
    return listOf(element = "13:7 $FEATURE_TEXT")
}
