import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// 版本号自动叠加：v<major>.<minor>.<patch>。
// 从第 13 个提交开始使用新规则，基线为 v0.1.0。
// patch 0–9，满 10 进 minor；minor 0–99，满 100 进 major。
// patch 为 0 是正式版，其余是测试 / 补丁版。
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

data class AutoVersion(val name: String, val code: Int)

fun autoVersion(commitCount: Int): AutoVersion {
    val baseCommit = 13
    val sequence = (commitCount - baseCommit).coerceAtLeast(0)
    val minorGroup = sequence / 10
    val major = (1 + minorGroup) / 100
    val minor = (1 + minorGroup) % 100
    val patch = sequence % 10
    return AutoVersion(
        name = "$major.$minor.$patch",
        code = major * 10000 + minor * 100 + patch,
    )
}

val resolvedVersion = autoVersion(autoVersionCode)
val autoVersionName = resolvedVersion.name

android {
    namespace = "com.mofukey"
    compileSdk = 36

    defaultConfig {
        applicationId = "circle.mofukey.top"
        minSdk = 23
        targetSdk = 35
        versionCode = resolvedVersion.code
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
    implementation("io.github.feice11:mochi-compose:0.8.8")
    implementation("io.github.feice11:mochi-icons:0.8.8")
    implementation("io.github.feice11:mochi-markdown:0.8.8")
    implementation("io.github.feice11:mochi-m3:0.8.8")
    implementation("io.github.feice11:mochi-ios:0.8.8")
    implementation("io.github.feice11:mochi-nothing:0.8.8")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
}
