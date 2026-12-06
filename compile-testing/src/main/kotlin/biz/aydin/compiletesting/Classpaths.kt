package biz.aydin.compiletesting

import java.io.File
import java.net.URL
import java.net.URLClassLoader

/**
 * Discovers the classpath of the running JVM, replacing kotlin-compile-testing's
 * `inheritClassPath = true` behaviour.
 */
internal object Classpaths {

    /**
     * Jar/directory entries currently visible to the class loaders (Gradle test workers
     * load the application classpath through a URL class loader) plus `java.class.path`.
     */
    fun currentJvmClasspath(): List<File> {
        val entries = LinkedHashSet<File>()
        val visited = HashSet<ClassLoader?>()

        var loader: ClassLoader? = Classpaths::class.java.classLoader
        while (loader != null && visited.add(loader)) {
            (loader as? URLClassLoader)?.urLs?.forEach { url -> urlToFile(url)?.let(entries::add) }
            loader = loader.parent
        }
        visited.add(null)
        System.getProperty("java.class.path").orEmpty()
            .split(File.pathSeparatorChar)
            .map(::File)
            .filterTo(entries) { it.exists() }
        return entries.toList()
    }

    private fun urlToFile(url: URL): File? =
        if (url.protocol == "file") runCatching { File(url.toURI()) }.getOrNull()?.takeIf { it.exists() } else null

    /**
     * KSP's own uber jars and this harness must not become part of the resolution
     * classpath; they contain relocated compiler internals that would only bloat indexing.
     */
    fun isKspInternalArtifact(file: File): Boolean =
        file.name.let { name ->
            name.startsWith("symbol-processing") ||
                name.startsWith("ksp-") ||
                name.startsWith("kctfork") ||
                name.startsWith("compile-testing") ||
                name.startsWith("kotlin-compiler") ||
                name.startsWith("kotlin-daemon")
        }
}
