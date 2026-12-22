package io.github.nakulov.strata.detekt.feature

import dev.detekt.api.Config
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.detekt.fixture.findLintLines
import io.kotest.core.spec.style.BehaviorSpec

class FeatureOnlyPassesPartsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "наследник: ${case.arg2}" },
        case(
            arg1 = makeClassFindings(),
            arg2 = "поле",
            arg3 = makeFeatureCode(body = "val limit: Int = 1"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "метод",
            arg3 = makeFeatureCode(body = "fun load() = Unit"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "init",
            arg3 = makeFeatureCode(body = "init { println() }"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "вложенный класс",
            arg3 = makeFeatureCode(body = "class Query"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "companion object",
            arg3 = makeFeatureCode(body = "companion object"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "val в конструкторе",
            arg3 = makeConstructorCode(parameter = "val actor: SearchActor"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "var в конструкторе",
            arg3 = makeConstructorCode(parameter = "var actor: SearchActor"),
        ),
        case(
            arg1 = makeAbstractFindings(),
            arg2 = "abstract с телом",
            arg3 = makeAbstractCode(),
        ),
        case(
            arg1 = makeAnonymousFindings(),
            arg2 = "анонимный object с телом",
            arg3 = makeAnonymousCode(),
        ),
        case(
            arg1 = makeIndirectFindings(),
            arg2 = "через промежуточный класс",
            arg3 = makeIndirectCode(),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "только передача частей",
            arg3 = makeConstructorCode(parameter = "actor: SearchActor"),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "функция рядом с классом",
            arg3 = makeNeighborFunctionCode(),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "тело не у Feature",
            arg3 = NOT_FEATURE_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "подавлено",
            arg3 = makeSuppressedCode(),
        ),
    ) { expected, _, code ->
        shouldReturnTest(expected) { FeatureOnlyPassesParts(Config.empty).findLintLines(code) }
    }

    shouldReturnTest(emptyList(), options = TestOptions(name = "родитель не определился — правило молчит")) {
        FeatureOnlyPassesParts(Config.empty).findLintLines(UNRESOLVED_PARENT_CODE, allowCompilationErrors = true)
    }
})
