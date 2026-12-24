import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

/**
 * Module boundary rules (spec §6.1, ADR-010). Pure function so it can be unit tested.
 * Returns a list of human readable violations; empty list = OK.
 */
object ModuleRules {
    private const val FEATURE = ":feature:"
    private val PURE_KOTLIN = setOf(":core:domain", ":core:parsing")
    private val ALLOWED_FOR_PURE = mapOf(
        ":core:domain" to emptySet(),
        ":core:parsing" to setOf(":core:domain"),
    )

    fun violations(modulePath: String, dependencyPaths: Collection<String>): List<String> {
        val result = mutableListOf<String>()
        if (modulePath.startsWith(FEATURE)) {
            dependencyPaths.filter { it.startsWith(FEATURE) }
                .forEach { result += "$modulePath must not depend on another feature ($it)" }
        }
        if (modulePath in PURE_KOTLIN) {
            val allowed = ALLOWED_FOR_PURE.getValue(modulePath)
            dependencyPaths.filterNot { it in allowed }
                .forEach { result += "$modulePath may only depend on $allowed (found $it)" }
        }
        if (modulePath.startsWith(":core:")) {
            dependencyPaths.filter { it.startsWith(FEATURE) || it == ":app" }
                .forEach { result += "$modulePath (core) must not depend on $it" }
        }
        return result
    }
}

private val CHECKED_CONFIGURATIONS = listOf("api", "implementation", "compileOnly", "runtimeOnly")

/** Registers `verifyModuleRules` and makes `check` depend on it. */
internal fun Project.configureModuleRules() {
    val modulePath = path // The project path; inside the task block `path` would be the task's own path.
    val verify = tasks.register("verifyModuleRules") {
        group = "verification"
        description = "Fails if this module breaks the module dependency rules (ADR-010)."
        val deps = provider {
            CHECKED_CONFIGURATIONS.mapNotNull { configurations.findByName(it) }
                .flatMap { it.dependencies.withType(ProjectDependency::class.java) }
                .map { it.path }
                .toSet()
        }
        doLast {
            val problems = ModuleRules.violations(modulePath, deps.get())
            if (problems.isNotEmpty()) throw GradleException(problems.joinToString("\n"))
        }
    }
    tasks.matching { it.name == "check" }.configureEach { dependsOn(verify) }
}
