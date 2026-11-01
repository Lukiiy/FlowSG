plugins {
    id("com.gradleup.shadow") version "9.6.1"
    kotlin("jvm")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.1.build.+")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib")
    compileOnly(files("lib/paper0.jar"))
    implementation(files("lib/mapling.jar"))
}

tasks {
    shadowJar {
        mergeServiceFiles()
        minimize()
        archiveClassifier.set("")
    }

    jar {
        enabled = false
    }

    build {
        dependsOn(shadowJar)
    }

    processResources {
        val props = mapOf("version" to version, "description" to project.description)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }
}

kotlin.jvmToolchain(25)