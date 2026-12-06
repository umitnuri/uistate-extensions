package biz.aydin.compiletesting

import com.google.devtools.ksp.impl.KotlinSymbolProcessing
import com.google.devtools.ksp.processing.KSPJvmConfig
import java.io.File
import java.nio.file.Files

/**
 * Compiles the configured [sources] with the KSP symbol processors registered via
 * [configureKsp], using KSP2's documented standalone entry point
 * (`KotlinSymbolProcessing(config, providers, logger).execute()`, see
 * google/ksp `docs/ksp2entrypoints.md`).
 *
 * Drop-in replacement for `com.tschuchort.compiletesting.KotlinCompilation` of the removed
 * `dev.zacsweers.kctfork:ksp` (kotlin-compile-testing) dependency. It implements exactly the
 * functionality this repository needs: run processors over in-memory sources, expose the
 * recorded messages, an [KotlinCompilation.ExitCode] and the KSP-generated sources laid out
 * under `<workingDir>/ksp/sources/{kotlin,resources}` with `<workingDir>/classes` as
 * [JvmCompilationResult.outputDirectory], mirroring the kctfork directory layout.
 *
 * Note: unlike the full kotlin-compile-testing stack, no JVM class files are produced and the
 * generated sources are not type-checked by a Kotlin compilation afterwards; processor logic
 * is validated here, end-to-end generated-code compilation remains covered by the `:app`
 * module which applies the processor through the regular Gradle KSP plugin.
 */
@OptIn(ExperimentalCompilerApi::class)
class KotlinCompilation {

    enum class ExitCode {
        OK,
        COMPILATION_ERROR,
        INTERNAL_ERROR,
    }

    /** Source files to run the symbol processors on. */
    var sources: List<SourceFile> = emptyList()

    /** When true, the classpath of the current JVM is handed to KSP for symbol resolution. */
    var inheritClassPath: Boolean = false

    /** Additional library jars/directories added to the KSP resolution classpath. */
    var libraries: List<File> = emptyList()

    /** JDK used for platform (JDK) symbol resolution; defaults to the running JDK. */
    var jdkHome: File? = null

    /** Working directory; a fresh temp directory is created per [compile] when null. */
    var workingDir: File? = null

    /** Kotlin source language version used for resolution (e.g. "2.0"). */
    var languageVersion: String = "2.0"

    /** Kotlin compiler API version used for resolution (e.g. "2.0"). */
    var apiVersion: String = "2.0"

    /** Target bytecode version string (e.g. "21"); inferred from the running JDK when unset. */
    var jvmTarget: String? = null

    internal val kspConfig = KspInvocationHandler()

    fun compile(): JvmCompilationResult {
        val work = workingDir ?: Files.createTempDirectory("kotlin-compile-testing").toFile()
        val outputDirectory = File(work, "classes").apply { mkdirs() }
        val kspDir = File(work, "ksp")
        val sourcesDir = File(work, "sources").apply { mkdirs() }
        val kotlinOutputDir = File(kspDir, "sources/kotlin").apply { mkdirs() }
        val resourceOutputDir = File(kspDir, "sources/resources").apply { mkdirs() }

        sources.forEach { it.writeToDir(sourcesDir) }

        val logger = RecordingLogger()
        val exitCode = try {
            val config = KSPJvmConfig.Builder().apply {
                moduleName = "main"
                sourceRoots = listOf(sourcesDir)
                javaSourceRoots = emptyList()
                commonSourceRoots = emptyList()
                friends = emptyList()
                libraries = resolveLibraries()
                processorOptions = kspConfig.processorOptions.toMap()

                projectBaseDir = work
                outputBaseDir = kspDir
                cachesDir = File(kspDir, "caches").apply { mkdirs() }
                classOutputDir = outputDirectory
                javaOutputDir = File(kspDir, "java").apply { mkdirs() }
                this.kotlinOutputDir = kotlinOutputDir
                this.resourceOutputDir = resourceOutputDir

                jdkHome = this@KotlinCompilation.jdkHome ?: File(System.getProperty("java.home"))
                jvmTarget = this@KotlinCompilation.jvmTarget ?: currentJvmTarget()
                languageVersion = this@KotlinCompilation.languageVersion
                apiVersion = this@KotlinCompilation.apiVersion

                incremental = kspConfig.incremental && workingDir != null
            }.build()

            when (KotlinSymbolProcessing(config, kspConfig.symbolProcessorProviders, logger).execute()) {
                KotlinSymbolProcessing.ExitCode.OK -> ExitCode.OK
                KotlinSymbolProcessing.ExitCode.PROCESSING_ERROR -> ExitCode.COMPILATION_ERROR
            }
        } catch (t: Throwable) {
            logger.exception(t)
            ExitCode.INTERNAL_ERROR
        }
        return JvmCompilationResult(exitCode, logger.messages(), outputDirectory)
    }

    /** Everything KSP is allowed to resolve against; KSP/compiler-internal jars are filtered out. */
    private fun resolveLibraries(): List<File> {
        val entries = libraries + if (inheritClassPath) Classpaths.currentJvmClasspath() else emptyList()
        return entries.filter { it.exists() }.distinct().filterNot(Classpaths::isKspInternalArtifact)
    }

    companion object {
        private fun currentJvmTarget(): String =
            System.getProperty("java.vm.specification.version") ?: "17"
    }
}
