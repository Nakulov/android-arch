package io.github.nakulov.strata.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider
import io.github.nakulov.strata.detekt.action.SingleActionMarker
import io.github.nakulov.strata.detekt.feature.FeatureOnlyPassesParts

/**
 * Набор правил detekt `strata`. Проверяет соглашения ядра Strata, которые не проверяет компилятор.
 *
 * ### Как работает
 * detekt находит набор сам, когда артефакт подключён через `detektPlugins`. Оба правила включены. Им нужны типы,
 * поэтому работают они только в задачах detekt с анализом типов.
 *
 * ### Пример
 * ```
 * dependencies {
 *     detektPlugins("io.github.nakulov.strata:strata-detekt:<версия>")
 * }
 * ```
 */
public class StrataRuleSetProvider : RuleSetProvider {

    override val ruleSetId: RuleSetId = RuleSetId(value = "strata")

    override fun instance(): RuleSet {
        return RuleSet(
            ruleSetId,
            listOf({ config -> FeatureOnlyPassesParts(config) }, { config -> SingleActionMarker(config) }),
        )
    }
}
