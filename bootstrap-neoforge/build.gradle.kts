loom {
    mods {
        maybeCreate(providers.gradleProperty("mod.id").get()).apply {
            sourceSet("main")
            sourceSet("main", ":api")
            sourceSet("main", ":runtime")
        }
    }
}

dependencies {
    val kotlinVersion = providers.gradleProperty("libs.kotlin").get()
    val irisVersion = rootProject.providers.gradleProperty("libs.iris.neoforge").get()
    val irisMcVersion = rootProject.providers.gradleProperty("libs.iris.neoforge.mc").get()

    neoForge(libs.neoforge)

    implementation(project(":api"))
    implementation(project(":runtime"))

    compileOnly("maven.modrinth:iris:$irisVersion+$irisMcVersion-neoforge")

    val klfVersion = providers.gradleProperty("mod.depend.klf_version").get()
    val klfLoaderVersion = providers.gradleProperty("mod.depend.klf_loader_version").get()
    implementation("dev.nyon:KotlinLangForge:$klfVersion-k$kotlinVersion-$klfLoaderVersion+neoforge")
}

tasks.jar {
    from(project(":api").sourceSets.main.get().output)
    from(project(":runtime").sourceSets.main.get().output)
}
