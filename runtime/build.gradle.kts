import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser

plugins {
    id("team.0mods.yaml2json")
}

dependencies {
    implementation(project(":api"))
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.5")
}

tasks.yaml2json {
    flatJsonMarker.set("#\$json_flat")
    flatSelfKey.set(".")

    // yaml2json 1.0 flattens language files but leaves key casing intact.
    doLast {
        val gson = GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create()
        for (yaml in yamlFiles.files) {
            if (yaml.readLines().none { it.trim() == "#\$json_lowercase" }) continue
            val relative = yaml.relativeTo(inputDir.get().asFile)
            val json = outputDir.get().asFile.resolve(relative.path.substringBeforeLast('.') + ".json")
            val entries = JsonParser.parseString(json.readText()).asJsonObject
            val normalized = JsonObject()
            for ((key, value) in entries.entrySet()) {
                val lower = key.lowercase()
                check(!normalized.has(lower)) { "Duplicate translation key $lower in $yaml" }
                normalized.add(lower, value)
            }
            json.writeText(gson.toJson(normalized) + "\n")
        }
    }
}
