pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "five-workplace-android"

include(":app")
include(":core:design")
include(":core:shell")
include(":core:testing")
include(":feature:now")
include(":feature:office")
include(":feature:chat")
include(":feature:work")
include(":feature:agents")
include(":feature:settings")
