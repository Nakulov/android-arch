package io.github.nakulov.strata.detekt.fixture

import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import dev.detekt.test.lintWithContext
import dev.detekt.test.utils.createEnvironment

// Исключение KT-TEST-6: находку detekt не сравнить с ожидаемым целиком — в ней PSI-элемент файла,
// поэтому тесты сравнивают строки «строка:столбец сообщение».
internal fun <T> T.findLintLines(
    code: String,
    allowCompilationErrors: Boolean = false,
): List<String> where T : Rule, T : RequiresAnalysisApi {
    return lintWithContext(
        createEnvironment(),
        code,
        allowCompilationErrors = allowCompilationErrors,
    )
        .map { finding ->
            val source = finding.entity
                .location
                .source
            "${source.line}:${source.column} ${finding.message}"
        }
}
