package biz.aydin.compiletesting

import com.google.devtools.ksp.impl.KotlinSymbolProcessing
import com.google.devtools.ksp.processing.KSPJvmConfig
import java.io.File
import java.nio.file.Files

@OptIn(ExperimentalCompilerApi::class)
class KotlinCompilation {

    enum class ExitCode {
        OK,
        COMPILATION_ERROR,
        INTERNAL_ERROR,
    }

    var sources: List<SourceFile> = emptyList()
    var inheritClassPath: Boolean = false
    var libraries: List<File> = emptyList()
    var jdkHome: File? = null
    var workingDir: File? = null
    var languageVersion: String = "2.0"
    var apiVersion: String = "2.0"
    var jvmTarget: String? = null

    internal val kspConfig = KspInvocationHandler()

    fun compile(): JvmCompilationResult {
        val work = workingDir ?: Files.createTempDirectory("kotlin-compile-testing").toFile()
        val outputDirectory = File(work, "classes").apply { mkdirs() }
        val kspDir = File(work, "ksp")
        val sourcesDir = File(work, "sources").apply { mkdirs() }
        val kotlinOutputDir = File(kspDir, "sources/kotlin").apply { mkdirs() }
        val resourceOutputDir = File(kspDir, "sources/resources").apply { mkdirs() }

        val logger = RecordingLogger()
        val exitCode = try {
            sources.forEach { it.writeToDir(sourcesDir) }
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

    private fun resolveLibraries(): List<File> {
        val entries = libraries + if (inheritClassPath) Classpaths.currentJvmClasspath() else emptyList()
        return entries.filter { it.exists() }.distinct().filterNot(Classpaths::isKspInternalArtifact)
    }

    companion object {
        private fun currentJvmTarget(): String =
            System.getProperty("java.vm.specification.version") ?: "17"
    }
}
