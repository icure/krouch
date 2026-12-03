import com.github.jk1.license.render.CsvReportRenderer
import com.github.jk1.license.render.ReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/*
 *    Copyright 2020 Taktik SA
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 *
 */

val kotlinVersion = "2.2.21"
val kotlinCoroutinesVersion = "1.8.1"
val asyncHttpVersion = "0.2.27-g528cb8c312"
val jacksonVersion = "2.19.1"
val nettyVersion = "4.1.122.Final"
val reactorNettyVersion = "1.2.7"
val slf4jVersion = "2.0.16"
val commonsCodecVersion = "1.16.1"
val guavaVersion = "33.4.8-jre"
val reactorVersion = "3.7.7"
val logbackVersion = "1.5.18"

plugins {
    kotlin("jvm") version "2.2.21"
    `maven-publish`
    id("com.github.jk1.dependency-license-report") version "2.0"
}

licenseReport {
    renderers = arrayOf<ReportRenderer>(CsvReportRenderer())
}

group = "org.taktik.couchdb"
// The version is computed by the Publish GitHub workflow and passed with -PgitVersion=...
version = providers.gradleProperty("gitVersion").orNull ?: "0.0.1-SNAPSHOT"

tasks.jar {
    manifest { attributes("Implementation-Version" to project.version) }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    withSourcesJar()
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    // Forwarded so a locally-running CouchDB on the default port doesn't collide with this project's own
    // ephemeral test container (see DockerSetupListener) - unset by default, so behavior is unchanged unless
    // explicitly overridden, e.g. -Dkrouch.test.couchdb.port=25984
    listOf(
        "krouch.test.couchdb.port",
        "krouch.test.couchdb.server.url",
        "krouch.test.couchdb.username",
        "krouch.test.couchdb.password",
        "krouch.test.couchdb.database.name",
    ).forEach { key -> System.getProperty(key)?.let { systemProperty(key, it) } }
}

repositories {
    mavenLocal()
    mavenCentral()
    maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
    maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
}

dependencies {
    api(group = "io.icure", name = "async-jackson-http-client", version = asyncHttpVersion)

    implementation(group = "com.fasterxml.jackson.core", name = "jackson-databind", version = jacksonVersion)
    implementation(group = "com.fasterxml.jackson.module", name = "jackson-module-kotlin", version = jacksonVersion)

    implementation(group = "org.jetbrains.kotlin", name = "kotlin-stdlib", version = kotlinVersion)
    implementation(group = "org.jetbrains.kotlin", name = "kotlin-reflect", version = kotlinVersion)
    implementation(group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version = kotlinCoroutinesVersion)
    implementation(group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-reactor", version = kotlinCoroutinesVersion)
    implementation(group = "org.jetbrains.kotlinx", name = "kotlinx-collections-immutable-jvm", version = "0.4.0")

    implementation(group = "org.slf4j", name = "slf4j-api", version = slf4jVersion)
    implementation(group = "commons-codec", name = "commons-codec", version = commonsCodecVersion)

    implementation(group = "com.google.guava", name = "guava", version = guavaVersion)

    implementation(group = "io.projectreactor", name = "reactor-core", version = reactorVersion)
    implementation(group = "io.projectreactor.netty", name = "reactor-netty", version = reactorNettyVersion)

    // Logging
    testImplementation(group = "org.slf4j", name = "jul-to-slf4j", version = slf4jVersion)
    testImplementation(group = "org.slf4j", name = "jcl-over-slf4j", version = slf4jVersion)
    testImplementation(group = "org.slf4j", name = "log4j-over-slf4j", version = slf4jVersion)
    testImplementation(group = "ch.qos.logback", name = "logback-classic", version = logbackVersion)
    testImplementation(group = "ch.qos.logback", name = "logback-access", version = logbackVersion)

    testImplementation(group = "io.projectreactor", name = "reactor-tools", version = reactorVersion)
    testImplementation(group = "org.junit.jupiter", name = "junit-jupiter", version = "5.8.0")
    testImplementation(group = "org.junit.platform", name = "junit-platform-launcher", version = "1.8.0")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
    repositories {
        // iCure's public Maven repository in Google Artifact Registry, next to async-jackson-http-client.
        maven {
            name = "ArtifactRegistry"
            url = uri(
                providers.gradleProperty("garMavenRepository").orNull
                    ?: "https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public"
            )
            // Artifact Registry's password authentication: a service-account key, base64-encoded.
            // The publish workflow derives it from the GCP_SA_KEY secret.
            credentials {
                username = "_json_key_base64"
                password = providers.environmentVariable("GAR_SA_KEY_BASE64").orNull
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}
