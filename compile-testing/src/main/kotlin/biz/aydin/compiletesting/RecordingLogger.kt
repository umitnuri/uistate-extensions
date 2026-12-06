package biz.aydin.compiletesting

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.FileLocation
import com.google.devtools.ksp.symbol.KSNode
import com.google.devtools.ksp.symbol.NonExistLocation
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Collects all KSP log output into a single string, mirroring
 * `JvmCompilationResult.messages` of the removed kotlin-compile-testing dependency.
 */
internal class RecordingLogger : KSPLogger {
    private val out = StringBuilder()

    fun messages(): String = out.toString()

    override fun logging(message: String, symbol: KSNode?) = write("v", message, symbol)

    override fun info(message: String, symbol: KSNode?) = write("i", message, symbol)

    override fun warn(message: String, symbol: KSNode?) = write("w", message, symbol)

    override fun error(message: String, symbol: KSNode?) = write("e", message, symbol)

    override fun exception(e: Throwable) {
        val stack = StringWriter().also { e.printStackTrace(PrintWriter(it)) }.toString()
        out.appendLine("exception: $stack")
    }

    private fun write(level: String, message: String, symbol: KSNode?) {
        val location = when (val loc = symbol?.location) {
            is FileLocation -> "${loc.filePath}:${loc.lineNumber}: "
            is NonExistLocation, null -> ""
        }
        out.appendLine("$level: $location$message")
    }
}
