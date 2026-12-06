package biz.aydin.compiletesting

import java.io.File

class SourceFile(val name: String, val contents: String) {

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
