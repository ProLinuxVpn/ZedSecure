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

        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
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

        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

rootProject.name = "ProLinux"
include(":app")
include(":shared")
include(":desktop")

// Surface build failure details as GitHub annotations (CI log access is limited).
gradle.buildFinished {
    val failure = result.failure
    if (failure != null) {
        var cur: Throwable? = failure
        val sb = StringBuilder()
        while (cur != null) {
            sb.append(cur.javaClass.name).append(": ").append(cur.message ?: "").append("\n")
            cur = cur.cause
        }
        val encoded = sb.toString().take(3000)
            .replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        println("::error::BUILDFAIL " + encoded)
    }
}
