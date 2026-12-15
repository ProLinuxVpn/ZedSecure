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


// Surface task failure details as GitHub annotations (CI log access is limited).
gradle.taskGraph.addTaskExecutionListener(object : org.gradle.api.execution.TaskExecutionListener {
    override fun beforeExecute(task: org.gradle.api.Task) {}
    override fun afterExecute(task: org.gradle.api.Task, state: org.gradle.api.tasks.TaskState) {
        val failure = state.failure
        if (failure != null) {
            var cur: Throwable? = failure
            val sb = StringBuilder()
            while (cur != null) {
                sb.append(cur.javaClass.name).append(": ").append(cur.message ?: "").append("\n")
                cur = cur.cause
            }
            try {
                val log = java.io.File(task.project.rootDir, "build.log")
                if (log.exists()) {
                    val errs = log.readLines().filter { it.startsWith("e: ") || it.contains("error:") }.takeLast(25)
                    if (errs.isNotEmpty()) sb.append("\n").append(errs.joinToString("\n"))
                }
            } catch (ignored: Exception) {
            }
            val encoded = sb.toString().take(6000)
                .replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
            System.err.println("::error::TASKFAIL " + task.path + " " + encoded)
        }
    }
})

tasks.configureEach {
    doFirst {
        println("::add-matcher::kotlin-matcher.json")
    }
}

gradle.buildFinished {
    val failure = this.failure
    if (true) {
        try {
            val log = java.io.File(rootDir, "build.log")
            val lines = if (log.exists()) log.readLines() else emptyList()
            val interesting = lines.filter {
                it.startsWith("e: ") || it.contains("error:") || it.contains("FAILED") ||
                    it.contains("What went wrong") || it.startsWith("> ") || it.contains("Execution failed")
            }.takeLast(30)
            val text = (listOf("BUILDRESULT failure=" + (failure?.message ?: "null") + " loglines=" + lines.size) + interesting + lines.takeLast(15)).joinToString("\n")
            text.chunked(1800).forEach { chunk ->
                val encoded = chunk.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
                System.err.println("::error::" + encoded)
            }
        } catch (ignored: Exception) {
        }
    }
}

System.err.println("::warning::ROOTSCRIPT-EVALUATED")
