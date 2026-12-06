/*
 * Result of a KotlinCompilation run (compile-testing replacement).
 */
package biz.aydin.compiletesting

import java.io.File

/**
 * Outcome of a [KotlinCompilation.compile] run.
 *
 * Drop-in replacement for the same-named class of the removed kotlin-compile-testing
 * dependency: [exitCode] reports the KSP run result, [messages] holds all recorded
 * log output and [outputDirectory] follows the kctfork layout so that
 * `outputDirectory.parentFile` is the working directory containing `ksp/sources/...`.
 */
class JvmCompilationResult(
    val exitCode: KotlinCompilation.ExitCode,
    val messages: String,
    val outputDirectory: File,
)
