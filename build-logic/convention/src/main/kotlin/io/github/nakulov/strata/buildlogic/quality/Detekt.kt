package io.github.nakulov.strata.buildlogic.quality

import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

private const val PROJECT_CONFIG = "detekt-project.yml"

// Правила проекта поверх стандарта: имена @Composable с заглавной и тестовые source set'ы KMP
// (`commonTest`, `desktopTest`), которые не попадают под маску `**/test/**` стандарта. Плагин `standards.kotlin` уже применён.
internal fun Project.configureDetektProjectConfig() {
    extensions.configure<DetektExtension> {
        config.from(rootProject.file(PROJECT_CONFIG))
    }
}
