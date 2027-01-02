import java.io.File
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
    sourceSets.main {
        kotlin.srcDir("../shared/src/commonMain/kotlin")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation("io.github.feice11:mochi-compose:0.8.8")
    implementation("io.github.feice11:mochi-icons:0.8.8")
    implementation("io.github.feice11:mochi-markdown:0.8.8")
    implementation("io.github.feice11:mochi-m3:0.8.8")
    implementation("io.github.feice11:mochi-ios:0.8.8")
    implementation("io.github.feice11:mochi-nothing:0.8.8")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation(compose.desktop.currentOs)
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.ui)
    testImplementation(kotlin("test"))
}

compose.desktop {
    application {
        mainClass = "com.mofukey.DesktopMainKt"
        jvmArgs += listOf("-Dmofukey.version=${desktopVersionName(rootDir)}")
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Mofukey"
            packageVersion = desktopVersionName(rootDir)
            description = "Mofukey"
        }
    }
}

fun desktopVersionName(projectDir: File): String {
    val count = runCatching {
        ProcessBuilder("git", "rev-list", "--count", "HEAD")
            .directory(projectDir)
            .redirectErrorStream(true)
            .start()
            .inputStream
            .bufferedReader()
            .use { it.readText().trim().toInt() }
    }.getOrDefault(1).coerceAtLeast(1)
    val sequence = (count - 13).coerceAtLeast(0)
    val minorGroup = sequence / 10
    val major = (1 + minorGroup) / 100
    val minor = (1 + minorGroup) % 100
    val patch = sequence % 10
    return "$major.$minor.$patch"
}
