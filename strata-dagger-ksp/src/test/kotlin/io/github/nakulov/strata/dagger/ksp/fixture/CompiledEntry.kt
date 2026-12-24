package io.github.nakulov.strata.dagger.ksp.fixture

import java.io.File

// outcome — код выхода и за ним ошибки без пути папки: сбой без сообщения не спутать с успехом. classpath — классы
// самого модуля и всех, что он подключил: так их видит следующий.
internal class CompiledEntry(
    val outcome: List<String>,
    val files: Map<String, String>,
    val classpath: List<File>,
)
