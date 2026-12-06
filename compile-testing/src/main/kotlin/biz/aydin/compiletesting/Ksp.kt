package biz.aydin.compiletesting

import com.google.devtools.ksp.processing.SymbolProcessorProvider

/**
 * KSP-specific configuration collected by [configureKsp].
 *
 * Drop-in replacement for the `configureKsp { ... }` DSL of the removed
 * `dev.zacsweers.kctfork:ksp` (kotlin-compile-testing) dependency. The providers
 * registered here are handed directly to KSP2's standalone runner, so no
 * ServiceLoader manifest is required.
 */
class KspInvocationHandler {
    /** In-process symbol processor providers to run for the compilation. */
    val symbolProcessorProviders: MutableList<SymbolProcessorProvider> = mutableListOf()

    /** Options passed to the processors via `SymbolProcessorEnvironment.options`. */
    val processorOptions: MutableMap<String, String> = mutableMapOf()

    internal var incremental: Boolean = true
}

/** Configures KSP processing for this compilation. */
fun KotlinCompilation.configureKsp(
    @Suppress("UNUSED_PARAMETER") usePlugin: Boolean = true,
    body: KspInvocationHandler.() -> Unit,
) {
    kspConfig.apply(body)
}

/** Whether KSP incremental caches are used. Standalone runs default to a fresh working dir per compile. */
var KotlinCompilation.kspIncremental: Boolean
    get() = kspConfig.incremental
    set(value) {
        kspConfig.incremental = value
    }
