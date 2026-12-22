package io.github.nakulov.strata.detekt.feature

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import io.github.nakulov.strata.detekt.type.isSubclassOf
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClassOrObject

private const val MESSAGE =
    "Наследник Feature только передаёт части в конструктор базы: убери тело и val/var конструктора, " +
        "логику перенеси в Actor, Reducer или процессор."

private val FEATURE = ClassId.fromString(string = "io/github/nakulov/strata/core/Feature")

internal class FeatureOnlyPassesParts(
    config: Config,
) : Rule(config, description = "Наследник Feature только передаёт части в конструктор базы."),
    RequiresAnalysisApi {

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        if (!hasOwnMembers(classOrObject) || !classOrObject.isSubclassOf(FEATURE)) return
        val entity = Entity.atName(classOrObject)
        val finding = Finding(entity, MESSAGE)
        report(finding)
    }

    private fun hasOwnMembers(classOrObject: KtClassOrObject): Boolean {
        val hasConstructorProperty = classOrObject.primaryConstructorParameters
            .any { parameter -> parameter.hasValOrVar() }
        return hasConstructorProperty || classOrObject.declarations
            .isNotEmpty()
    }
}
