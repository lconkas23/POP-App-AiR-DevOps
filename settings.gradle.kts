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
        maven {
            url = uri("https://cardinalcommerceprod.jfrog.io/artifactory/android")
            credentials {
                // Čita se iz ~/.gradle/gradle.properties (ili env varijabli) da token ne bude u repozitoriju
                username = providers.gradleProperty("cardinalUsername").orNull ?: System.getenv("CARDINAL_USERNAME")
                password = providers.gradleProperty("cardinalPassword").orNull ?: System.getenv("CARDINAL_PASSWORD")
            }
        }
    }
}

rootProject.name = "POPApp"
include(":app")
include(":core")
include(":login_username_password")
include(":ws")
