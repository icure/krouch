rootProject.name = "krouch"
pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
        maven { url = uri("https://plugins.gradle.org/m2/") }
        maven { url = uri("https://jitpack.io") }
    }
}
