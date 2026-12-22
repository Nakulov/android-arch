package io.github.nakulov.strata.detekt.action

import dev.detekt.api.Config
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.detekt.fixture.findLintLines
import io.kotest.core.spec.style.BehaviorSpec

class SingleActionMarkerSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "действие: ${case.arg2}" },
        case(
            arg1 = makeTwoMarkersFindings(),
            arg2 = "два маркера",
            arg3 = TWO_MARKERS_CODE,
        ),
        case(
            arg1 = makeNoMarkerFindings(),
            arg2 = "без маркера",
            arg3 = NO_MARKER_CODE,
        ),
        case(
            arg1 = makeInheritedSecondMarkerFindings(),
            arg2 = "второй маркер через родителя",
            arg3 = INHERITED_SECOND_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "один маркер",
            arg3 = ONE_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "маркер через родителя",
            arg3 = INHERITED_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "interface, sealed и abstract без маркера",
            arg3 = NOT_CONCRETE_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "не Action",
            arg3 = NOT_ACTION_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "подавлено",
            arg3 = SUPPRESSED_MARKERS_CODE,
        ),
    ) { expected, _, code ->
        shouldReturnTest(expected) { SingleActionMarker(Config.empty).findLintLines(code) }
    }

    shouldReturnTest(emptyList(), options = TestOptions(name = "родитель не определился — правило молчит")) {
        SingleActionMarker(Config.empty).findLintLines(UNRESOLVED_PARENT_CODE, allowCompilationErrors = true)
    }
})
