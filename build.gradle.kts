plugins {
    base
    id("dev.architectury.loom-no-remap") apply false
    id("team.0mods.yaml2json") apply false
    kotlin("jvm") apply false
    kotlin("plugin.serialization") apply false
}

fun prop(key: String) = providers.gradleProperty(key).get()
val mc = prop("libs.minecraft")
val modVersion = prop("mod.version")
val releaseVersion = "$modVersion+mc$mc"
val catalog = libs

allprojects {
    group = prop("mod.group")
    version = releaseVersion
}

subprojects {
    if (path == ":additions") return@subprojects
    apply(plugin = "dev.architectury.loom-no-remap")
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    }
    repositories {
        if (name.endsWith("neoforge")) maven("https://maven.neoforged.net/releases/")
        maven("https://repo.spongepowered.org/repository/maven-public/") {
            content { includeGroup("org.spongepowered") }
        }
        maven("https://api.modrinth.com/maven") {
            content { includeGroup("maven.modrinth") }
        }
        maven("https://repo.nyon.dev/releases") {
            content { includeGroup("dev.nyon") }
        }
    }
    dependencies {
        "minecraft"("com.mojang:minecraft:$mc")
        // Loom annotates vanilla client classes with Fabric environment annotations.
        if (name == "api" || name == "runtime") {
            "compileOnly"(catalog.fabric.loader)
        }
        "compileOnly"(catalog.bundles.kotlinx.serialization)
        "compileOnly"(catalog.bundles.kotlinx.coroutines)
        "compileOnly"(kotlin("reflect"))
        "compileOnly"("org.spongepowered:mixin:0.8.7")
        "compileOnly"("org.ow2.asm:asm:9.10.1")
    }

    val oddities = path.startsWith(":additions:")
    val metadata = mapOf(
        "modId" to if (oddities) "escr_oddities" else prop("mod.id"),
        "modName" to if (oddities) "EsCR Oddities" else prop("mod.name"),
        "modDesc" to if (oddities) "Optional integrations for Essential Craft: Reimagined" else prop("mod.description"),
        "modVersion" to modVersion,
        "modLicense" to prop("mod.license"),
        "modAuthors" to "AlgorithmLX",
        "minecraftVersion" to mc,
        "fabricLoaderVersion" to catalog.versions.fabric.loader.get(),
        "neoforgeVersion" to catalog.versions.neoforge.get(),
        "klfVersion" to prop("mod.depend.klf_version")
    )
    tasks.named<ProcessResources>("processResources") {
        inputs.properties(metadata)
        filesMatching(listOf("fabric.mod.json", "META-INF/neoforge.mods.toml")) {
            expand(metadata)
        }
    }
}

fun universalJar(taskName: String, archive: String, modId: String, modGroup: String, prefix: String) =
    tasks.register<Jar>(taskName) {
        group = "build"
        archiveBaseName.set(archive)
        archiveVersion.set(releaseVersion)
        destinationDirectory.set(layout.buildDirectory.dir("libs"))
        val metadata = mapOf(
            "archive" to archive, "modId" to modId, "modGroup" to modGroup,
            "release" to releaseVersion, "license" to prop("mod.license")
        )
        inputs.properties(metadata)
        from("gradle/universal") { expand(metadata) }
        for (loader in listOf("fabric", "neoforge")) {
            from(project("$prefix$loader").tasks.named<Jar>("jar").flatMap { it.archiveFile }) {
                into("META-INF/jarjar")
                rename { "$loader.jar" }
            }
        }
    }

val universalJar = universalJar("universalJar", rootProject.name, prop("mod.id"), group.toString(), ":bootstrap-")
val odditiesJar = universalJar("odditiesJar", "EsCR-Oddities", "escr_oddities", "$group.additions", ":additions:")

tasks.assemble { dependsOn(universalJar, odditiesJar) }
