pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "flivo"
include(":app")
include(":core:model")
include(":core:designsystem")
include(":core:network")
include(":core:data")
include(":feature:auth")
include(":feature:home")
include(":feature:credits")
include(":feature:payments")
include(":feature:profile")
include(":feature:notifications")
include(":feature:support")
