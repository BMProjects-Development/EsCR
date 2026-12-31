dependencies {
    neoForge(libs.neoforge)
    compileOnly(project(":api"))
    compileOnly(project(":bootstrap-neoforge"))
    implementation(project(":additions:common"))
}

tasks.jar {
    from(project(":additions:common").sourceSets.main.get().output)
}
