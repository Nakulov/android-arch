package io.github.nakulov.strata.navigation.host.saving

private const val VALUE_KEY = "count"

fun makeSavedValues(): Map<String, List<Any?>> {
    return mapOf(VALUE_KEY to listOf(element = "сохранённое"))
}

fun makeFirstSceneValues(): Map<String, List<Any?>> {
    return mapOf(VALUE_KEY to listOf(element = "первая сцена"))
}

fun makeSecondSceneValues(): Map<String, List<Any?>> {
    return mapOf(VALUE_KEY to listOf(element = "вторая сцена"))
}
