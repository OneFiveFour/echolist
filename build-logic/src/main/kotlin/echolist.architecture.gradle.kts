import org.gradle.api.artifacts.ProjectDependency

plugins { base }

val kotlinVersion = extensions.getByType<VersionCatalogsExtension>().named("libs")
    .findVersion("kotlin").get().requiredVersion
val architectureKotlinParser = configurations.detachedConfiguration(
    dependencies.create("org.jetbrains.kotlin:kotlin-compiler-embeddable:$kotlinVersion")
)

val architecture = tasks.register<VerifyArchitecture>("verifyArchitecture") {
    group = "verification"
    description = "Checks the project graph, Clean Architecture source boundaries and Kotlin conditional and Boolean naming rules."
    repository.set(layout.projectDirectory)
    kotlinParserClasspath.from(architectureKotlinParser)
    sources.from(fileTree("app/src") { include("*Main/**/*.kt") })
    sources.from(fileTree("apps") { include("*/src/*Main/**/*.kt", "*/src/main/**/*.kt") })
    sources.from(fileTree("core") { include("*/src/*Main/**/*.kt") })
    sources.from(fileTree("features") { include("*/src/*Main/**/*.kt") })
    kotlinSources.from(fileTree(layout.projectDirectory) {
        include("*.gradle.kts", "app/**/*.gradle.kts", "app/src/**/*.kt")
        include("apps/*/*.gradle.kts", "apps/*/src/**/*.kt")
        include("core/*/*.gradle.kts", "core/*/src/**/*.kt")
        include("features/*/*.gradle.kts", "features/*/src/**/*.kt")
        include("build-logic/*.gradle.kts", "build-logic/src/**/*.kt", "build-logic/src/**/*.kts")
        exclude("**/build/**", "**/.gradle/**")
    })
}

gradle.projectsEvaluated {
    val graph = rootProject.subprojects.filter { it.buildFile.exists() }.associate { module ->
        module.path to module.configurations.flatMap { configuration ->
            configuration.dependencies.withType<ProjectDependency>().map { it.path }
        // AGP adds a self-project dependency for its test components.
        }.filter { it != module.path }.distinct().sorted()
    }
    architecture.configure { dependencies.set(graph) }
}

tasks.named("check") { dependsOn(architecture) }
