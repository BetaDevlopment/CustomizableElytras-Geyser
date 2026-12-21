plugins { java }
group = "nl.galaxymodz"
version = rootProject.version
repositories {
    mavenCentral()
    maven("https://repo.opencollab.dev/main/")
    maven("https://repo.opencollab.dev/maven-snapshots/")
}
dependencies {
    compileOnly("org.geysermc.geyser:api:2.12.2-SNAPSHOT")
}
java { toolchain.languageVersion = JavaLanguageVersion.of(21) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8"; options.release = 21 }
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("extension.yml") { expand("version" to project.version) }
    // the wings pack is built by tools/generate_wings.py and committed in geyser/
    from(rootProject.file("geyser/ElytrasGeyser_Wings.mcpack"))
}
tasks.jar { archiveFileName.set("ElytrasGeyserExtension-${project.version}.jar") }
