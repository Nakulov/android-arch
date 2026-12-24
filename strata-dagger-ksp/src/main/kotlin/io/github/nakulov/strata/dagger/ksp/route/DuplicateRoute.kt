package io.github.nakulov.strata.dagger.ksp.route

// Маршрут, который объявлен больше одного раза: entries — все его объявления.
internal data class DuplicateRoute(
    val route: String,
    val entries: List<String>,
) {

    val message: String
        get() {
            val places = if (entries.size == 2) {
                "дважды: ${entries.joinToString(separator = " и ")}"
            } else {
                "несколько раз: ${entries.joinToString()}"
            }
            return "Маршрут $route объявлен $places. Оставь одно объявление"
        }
}
