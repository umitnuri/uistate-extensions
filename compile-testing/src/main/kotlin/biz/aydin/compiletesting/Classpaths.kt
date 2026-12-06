package biz.aydin.compiletesting

import java.io.File

internal object Classpaths {

    fun currentJvmClasspath(): List<File> =
        System.getProperty("java.class.path").orEmpty()
            .split(File.pathSeparatorChar)
            .map(::File)
            .filter { it.exists() }

    fun isKspInternalArtifact(file: File): Boolean =
        prefixes.any { file.name.startsWith(it) }

    private val prefixes = listOf("symbol-processing", "ksp-", "kctfork", "compile-testing", "kotlin-compiler", "kotlin-daemon")
}
