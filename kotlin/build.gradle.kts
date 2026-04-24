plugins {
    kotlin("jvm") version "2.0.21"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.github.ajalt.mordant:mordant:2.7.2")
}

application {
    mainClass.set("MainKt")
}

kotlin {
    jvmToolchain(17)
}
