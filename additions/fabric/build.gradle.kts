dependencies {
    implementation(libs.fabric.loader)
    compileOnly(project(":api"))
    compileOnly(project(":bootstrap-fabric"))
    implementation(project(":additions:common"))
}

tasks.jar {
    from(project(":additions:common").sourceSets.main.get().output)
}
