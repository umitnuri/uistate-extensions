package biz.aydin.compiletesting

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
