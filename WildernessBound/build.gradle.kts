plugins {
    java
}

group = "net.wildernessbound"
version = "1.0.3"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Paper 26.3 API - https://repo.papermc.io
    compileOnly("io.papermc.paper:paper-api:26.3-R0.1-SNAPSHOT")
}

tasks.processResources {
    // keep plugin.yml / config.yml as-is
    filesMatching("plugin.yml") {
        expand("version" to project.version)
    }
}

tasks.jar {
    archiveBaseName.set("WildernessBound")
    archiveVersion.set("")
    manifest {
        attributes(
            "Implementation-Title" to "WildernessBound",
            "Implementation-Version" to project.version
        )
    }
}
