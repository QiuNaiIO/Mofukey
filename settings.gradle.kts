pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Mofukey"
if (providers.gradleProperty("desktopOnly").orNull == "true") {
    include(":desktopApp")
} else {
    include(":app")
    include(":desktopApp")
}
