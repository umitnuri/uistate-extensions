package biz.aydin.compiletesting

import java.io.File

/**
 * A single in-memory or on-disk source file handed to [KotlinCompilation].
 *
 * Drop-in replacement for the same-named class of the removed
 * `dev.zacsweers.kctfork:ksp` (kotlin-compile-testing) dependency.
 */
class SourceFile(val name: String, val contents: String) {

    /** Writes this source file into [dir] and returns the written file. */
    fun writeToDir(dir: File): File =
        File(dir, name).apply {
            parentFile?.mkdirs()
            writeText(contents)
        }

    companion object {
        fun kotlin(name: String, contents: String, trimIndent: Boolean = true): SourceFile =
            SourceFile(name, if (trimIndent) contents.trimIndent() else contents)

        fun kotlin(name: String, contents: File): SourceFile =
            SourceFile(name, contents.readText())

        fun java(name: String, contents: String, trimIndent: Boolean = true): SourceFile =
            SourceFile(name, if (trimIndent) contents.trimIndent() else contents)

        fun java(name: String, contents: File): SourceFile =
            SourceFile(name, contents.readText())
    }
}
