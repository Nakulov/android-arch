package io.github.nakulov.strata.dagger.ksp.duplicate

// Маршрут или контракт, который объявлен больше одного раза: entries — все его объявления.
internal data class Duplicate(
    val kind: DeclaredKind,
    val name: String,
    val entries: List<String>,
) {

    val message: String
        get() {
            val places = if (entries.size == 2) {
                "дважды: ${entries.joinToString(separator = " и ")}"
            } else {
                "несколько раз: ${entries.joinToString()}"
            }
            return "${kind.title} $name объявлен $places. Оставь одно объявление"
        }
}
