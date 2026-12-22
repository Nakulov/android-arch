package io.github.nakulov.strata.detekt.action

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import io.github.nakulov.strata.detekt.type.isSubclassOf
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject

private const val TWO_MARKERS_MESSAGE =
    "Действие помечено и Wish, и Internal: оставь один маркер — Wish, если действие приходит снаружи, " +
        "Internal, если фича отправляет его себе сама."
private const val NO_MARKER_MESSAGE =
    "Действие без маркера нельзя отправить: добавь Wish, если действие приходит снаружи, " +
        "или Internal, если фича отправляет его себе сама."

private val ACTION = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Action")
private val WISH = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Wish")
private val INTERNAL = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Internal")

internal class SingleActionMarker(
    config: Config,
) : Rule(config, description = "Действие помечено ровно одним маркером: Wish или Internal."),
    RequiresAnalysisApi {

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        if (!isConcrete(classOrObject) || !classOrObject.isSubclassOf(ACTION)) return
        val message = findProblem(classOrObject) ?: return
        val entity = Entity.atName(classOrObject)
        val finding = Finding(entity, message)
        report(finding)
    }

    // Маркер выбирает конкретное действие: у интерфейса, sealed и abstract его ещё может не быть.
    private fun isConcrete(classOrObject: KtClassOrObject): Boolean {
        val isInterface = classOrObject is KtClass && classOrObject.isInterface()
        return !isInterface &&
            !classOrObject.hasModifier(KtTokens.SEALED_KEYWORD) &&
            !classOrObject.hasModifier(KtTokens.ABSTRACT_KEYWORD)
    }

    private fun findProblem(action: KtClassOrObject): String? {
        val isWish = action.isSubclassOf(WISH)
        val isInternal = action.isSubclassOf(INTERNAL)
        return when {
            isWish && isInternal -> TWO_MARKERS_MESSAGE
            !isWish && !isInternal -> NO_MARKER_MESSAGE
            else -> null
        }
    }
}
