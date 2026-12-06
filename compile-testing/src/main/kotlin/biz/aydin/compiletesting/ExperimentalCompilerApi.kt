package biz.aydin.compiletesting

/**
 * Opt-in marker for compiler-facing API surface of this module.
 *
 * Mirrors the annotation of the same name used by kotlin-compile-testing (and the Kotlin
 * compiler plugin API), so consumers keep the `@OptIn(ExperimentalCompilerApi::class)`
 * discipline without depending on `kotlin-compiler-embeddable`.
 */
@RequiresOptIn(
    level = RequiresOptIn.Level.WARNING,
    message = "This compiler API is experimental and may be removed or changed without notice.",
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.TYPEALIAS,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.PROPERTY_SETTER,
    AnnotationTarget.PROPERTY_GETTER,
)
annotation class ExperimentalCompilerApi
