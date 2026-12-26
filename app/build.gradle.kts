import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// 版本号自动叠加：versionName = 0.0.<Git 提交数>，versionCode 取同一个提交数。
// 仓库第一个提交为 v0.0.1，此后每次提交自动变为 v0.0.2、v0.0.3……
// 没有 Git 历史时回退到 0.0.1，保证源码压缩包也能直接构建。
fun gitCommitCount(projectDir: File): Int = runCatching {
    ProcessBuilder("git", "rev-list", "--count", "HEAD")
        .directory(projectDir)
        .redirectErrorStream(true)
        .start()
        .inputStream
        .bufferedReader()
        .use { reader -> reader.readText().trim().toInt() }
}.getOrDefault(1).coerceAtLeast(1)

val autoVersionCode = gitCommitCount(rootDir)
val autoVersionName = "0.0.$autoVersionCode"

android {
    namespace = "com.mofukey"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mofukey"
        minSdk = 23
        targetSdk = 35
        versionCode = autoVersionCode
        versionName = autoVersionName
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    sourceSets["main"].java.srcDir("../shared/src/commonMain/kotlin")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // 使用 Maven Central 当前已发布的最新稳定版；两个 Mochi 模块保持同一版本。
    implementation("io.github.feice11:mochi-compose:0.7.0")
    implementation("io.github.feice11:mochi-icons:0.7.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
}
