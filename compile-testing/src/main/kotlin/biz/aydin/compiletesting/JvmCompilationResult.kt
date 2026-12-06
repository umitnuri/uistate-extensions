package biz.aydin.compiletesting

import java.io.File

class JvmCompilationResult(
    val exitCode: KotlinCompilation.ExitCode,
    val messages: String,
    val outputDirectory: File,
)
