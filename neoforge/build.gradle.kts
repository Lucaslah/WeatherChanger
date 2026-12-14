plugins {
    java
    id("net.neoforged.moddev")
}

base {
    archivesName.set("${rootProject.property("archives_base_name")}-neoforge")
}

sourceSets {
    named("main") {
        java.srcDir("../common/src/main/java")
        resources.srcDir("../common/src/main/resources")
    }
}

val mixinConfig = "weatherchanger.mixins.json"

neoForge {
    version = rootProject.property("neoforge.version").toString()

    runs {
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", rootProject.property("mod_id").toString())
        }

        create("client") {
            client()
        }

        create("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        create(rootProject.property("mod_id").toString()) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.10.1")
    annotationProcessor("org.spongepowered:mixin:${rootProject.property("mixin_version")}:processor")
}

tasks.named<JavaCompile>("compileJava") {
    options.compilerArgs.add("-AoutRefMapFile=${layout.buildDirectory.file("tmp/mixin/compileJava/weatherchanger.refmap.json").get().asFile}")
}

tasks.named<ProcessResources>("processResources") {
    val properties = mapOf(
        "version" to project.version,
        "mod_id" to rootProject.property("mod_id"),
        "minecraft_version" to rootProject.property("minecraft_version"),
        "minecraft_version_upper_bound" to rootProject.property("minecraft_version_upper_bound"),
        "java_version" to rootProject.property("java_version"),
        "neoforge_version" to rootProject.property("neoforge.version"),
        "shared_icon" to file("../assets/logo.png").path
    )

    inputs.properties(properties)

    from(file("../assets/logo.png")) {
        into("")
        rename { "icon.png" }
    }

    filesMatching("META-INF/neoforge.mods.toml") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    from("../LICENSE.md")
    from(layout.buildDirectory.file("tmp/mixin/compileJava/weatherchanger.refmap.json"))

    manifest {
        attributes("MixinConfigs" to mixinConfig)
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion.set(
        JavaLanguageVersion.of(rootProject.property("java_version").toString().toInt())
    )
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}
