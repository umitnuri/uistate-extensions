package biz.aydin.compiletesting

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCompilerApi::class)
class KotlinCompilationTest {

    @JvmField
    @Rule
    val tmp = TemporaryFolder()

    private fun provider(logLevels: Boolean, generate: Boolean) = SymbolProcessorProvider { env: SymbolProcessorEnvironment ->
        object : SymbolProcessor {
            var done = false
            override fun process(resolver: Resolver): List<KSAnnotated> {
                if (!done) {
                    if (logLevels) {
                        val file = resolver.getAllFiles().first()
                        env.logger.logging("logged with symbol", file)
                        env.logger.info("info with symbol", file)
                        env.logger.warn("warn with symbol", file)
                    }
                    if (generate) {
                        val files = resolver.getAllFiles().toList().toTypedArray()
                        env.codeGenerator.createNewFile(Dependencies(false, *files), "p1", "Generated").use {
                            it.write("package p1".toByteArray())
                        }
                    }
                    done = true
                }
                return emptyList()
            }
        }
    }

    @Test
    fun `runs KSP and lays out generated sources like kctfork`() {
        val compilation = KotlinCompilation().apply {
            sources = listOf(SourceFile.kotlin("Sample.kt", "package p1\nclass Sample"))
            inheritClassPath = true
            workingDir = tmp.root
            jvmTarget = "17"
            configureKsp {
                symbolProcessorProviders += provider(logLevels = true, generate = true)
                processorOptions["opt"] = "value"
            }
            kspIncremental = false
            assertEquals(false, kspIncremental)
        }
        val result = compilation.compile()
        assertEquals(result.messages, KotlinCompilation.ExitCode.OK, result.exitCode)
        val work = result.outputDirectory.parentFile!!
        assertTrue(File(work, "ksp/sources/kotlin/p1/Generated.kt").readText().contains("package p1"))
        assertTrue(result.messages.contains("info with symbol"))
        assertTrue(result.messages.contains("warn with symbol"))
    }

    @Test
    fun `processor errors map to COMPILATION_ERROR`() {
        val failing = SymbolProcessorProvider { env ->
            object : SymbolProcessor {
                override fun process(resolver: Resolver): List<KSAnnotated> {
                    env.logger.error("processor said no", resolver.getAllFiles().first())
                    return emptyList()
                }
            }
        }
        val result = KotlinCompilation().apply {
            sources = listOf(SourceFile.kotlin("Sample.kt", "package p1\nclass Sample"))
            configureKsp { symbolProcessorProviders += failing }
        }.compile()
        assertEquals(KotlinCompilation.ExitCode.COMPILATION_ERROR, result.exitCode)
        assertTrue(result.messages.contains("processor said no"))
    }

    @Test
    fun `io failures map to INTERNAL_ERROR`() {
        val blocker = tmp.newFile("not-a-directory")
        val result = KotlinCompilation().apply {
            sources = listOf(SourceFile.kotlin("Sample.kt", "package p1"))
            workingDir = blocker
            configureKsp { symbolProcessorProviders += provider(logLevels = false, generate = false) }
        }.compile()
        assertEquals(KotlinCompilation.ExitCode.INTERNAL_ERROR, result.exitCode)
        assertTrue(result.messages.contains("exception:"))
    }
}
