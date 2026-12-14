plugins {
    base
}

val javaVersion = providers.gradleProperty("java_version").get().toInt()

fun gitOutput(vararg args: String): String? = try {
    val process = ProcessBuilder(listOf("git", *args))
        .directory(rootDir)
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().readText().trim()
    process.waitFor()
    if (process.exitValue() == 0 && output.isNotEmpty()) output else null
} catch (e: Exception) {
    null
}

val resolvedVersion: String = if (hasProperty("mod_version")) {
    property("mod_version").toString()
} else {
    System.getenv("MOD_VERSION")?.takeIf { it.isNotBlank() }
        ?: gitOutput("tag", "--points-at", "HEAD")
            ?.split("\n")
            ?.map { it.trim().removePrefix("v") }
            ?.firstOrNull { it.isNotEmpty() }
        ?: gitOutput("rev-parse", "--short", "HEAD")
        ?: "unknown"
}

subprojects {
    apply(plugin = "java")

    extensions.configure<org.gradle.api.plugins.JavaPluginExtension> {
        toolchain.languageVersion.set(org.gradle.jvm.toolchain.JavaLanguageVersion.of(javaVersion))
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(javaVersion)
    }
}

allprojects {
    apply(plugin = "maven-publish")

    version = resolvedVersion

    group = properties["maven_group"].toString()
}

tasks.named("build") {
    dependsOn(":fabric:build", ":forge:build", ":neoforge:build")
}
