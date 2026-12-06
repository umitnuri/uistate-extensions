package biz.aydin.compiletesting

import com.google.devtools.ksp.processing.SymbolProcessorProvider

class KspInvocationHandler {
    val symbolProcessorProviders: MutableList<SymbolProcessorProvider> = mutableListOf()
    val processorOptions: MutableMap<String, String> = mutableMapOf()
    internal var incremental: Boolean = true
}

fun KotlinCompilation.configureKsp(
    @Suppress("UNUSED_PARAMETER") usePlugin: Boolean = true,
    body: KspInvocationHandler.() -> Unit,
) {
    kspConfig.apply(body)
}

var KotlinCompilation.kspIncremental: Boolean
    get() = kspConfig.incremental
    set(value) {
        kspConfig.incremental = value
    }
