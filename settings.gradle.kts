pluginManagement {
    repositories {
        // Mirror cadangan untuk mengurangi kegagalan HTTP 429 dari Maven Central.
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Mirror Maven Central; repositori resmi tetap menjadi fallback.
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        mavenCentral()
    }
}

rootProject.name = "KasirPintar"
include(":app")
