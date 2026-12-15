plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
}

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
        System.err.println("::error::BUILDFAIL " + encoded)
    }
}
