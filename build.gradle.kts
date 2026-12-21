plugins { java }
group = "nl.galaxymodz"
version = "2.0.0-beta.1"
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.opencollab.dev/main/")
    maven("https://repo.opencollab.dev/maven-snapshots/")
    maven("https://repo.codemc.io/repository/maven-releases/")
    maven("https://repo.codemc.io/repository/maven-snapshots/")
}
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("org.geysermc.floodgate:api:2.2.4-SNAPSHOT")
    compileOnly("com.github.retrooper:packetevents-spigot:2.7.0")
    compileOnly("org.geysermc.geyser:api:2.12.2-SNAPSHOT")
}
java { toolchain.languageVersion = JavaLanguageVersion.of(21) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8"; options.release = 21 }
tasks.jar { archiveFileName.set("CustomizableElytrasGeyser-${project.version}.jar") }
tasks.processResources { from(file("geyser/wings.json")) }
