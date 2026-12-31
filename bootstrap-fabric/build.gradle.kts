loom {
    mods {
        maybeCreate(providers.gradleProperty("mod.id").get()).apply {
            sourceSet("main")
            sourceSet("main", ":api")
            sourceSet("main", ":runtime")
        }
    }

    runs {
        named("client") {
            programArguments.addAll(listOf("--username", "AlgorithmLX"))
        }
    }
}

dependencies {
    val irisVersion = rootProject.providers.gradleProperty("libs.iris").get()

    implementation(libs.bundles.fabricmc)
    implementation(libs.fabric.language.kotlin)

    implementation(project(":api"))
    implementation(project(":runtime"))

    compileOnly("maven.modrinth:iris:$irisVersion+${providers.gradleProperty("libs.minecraft").get()}-fabric")
}

tasks.jar {
    from(project(":api").sourceSets.main.get().output)
    from(project(":runtime").sourceSets.main.get().output)
}
