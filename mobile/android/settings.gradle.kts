pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // Optional mirrors for networks where Google Maven is unreachable.
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Optional mirrors for networks where Google Maven is unreachable.
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
    }
}

rootProject.name = "CAMAI"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:camera")
include(":domain")
include(":data")
