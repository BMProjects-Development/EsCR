repositories {
    maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
    maven("https://maven.shedaniel.me") { content { includeGroup("me.shedaniel") } }
    maven("https://maven.terraformersmc.com/releases") { content { includeGroup("dev.emi") } }
}

dependencies {
    compileOnly(project(":api"))
    compileOnly(project(":runtime"))
    compileOnly("mezz.jei:jei-26.3-common-api:31.16.0.87") { isTransitive = false }
    compileOnly("me.shedaniel:RoughlyEnoughItems-api:26.3.824") { isTransitive = false }
    compileOnly("dev.emi:emi-neoforge:1.1.24+1.21.1:api") { isTransitive = false }
}
