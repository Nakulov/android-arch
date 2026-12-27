package io.github.nakulov.strata.dagger.ksp.duplicate

import com.squareup.kotlinpoet.ClassName

// Маршрут или контракт, который объявлен больше одного раза: entries — все его объявления.
internal data class Duplicate(
    val kind: DeclaredKind,
    val name: String,
    val entries: List<String>,
    // null — у контракта.
    val stack: ClassName? = null,
) {

    val message: String
        get() {
            val places = if (entries.size == 2) {
                "дважды: ${entries.joinToString(separator = " и ")}"
            } else {
                "несколько раз: ${entries.joinToString()}"
            }
            val stackPlace = stack?.let { stackClass -> "в ${stackClass.simpleName} " }
                .orEmpty()
            return "${kind.title} $name объявлен $stackPlace$places. Оставь одно объявление"
        }
}
