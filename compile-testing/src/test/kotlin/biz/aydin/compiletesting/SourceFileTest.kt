package biz.aydin.compiletesting

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SourceFileTest {

    @JvmField
    @Rule
    val tmp = TemporaryFolder()

    @Test
    fun `kotlin source trims indentation by default`() {
        val source = SourceFile.kotlin("A.kt", "    package p1\n    class A")
        assertEquals("package p1\nclass A", source.contents)
    }

    @Test
    fun `kotlin source keeps indentation when asked`() {
        val source = SourceFile.kotlin("A.kt", "    package p1", trimIndent = false)
        assertEquals("    package p1", source.contents)
    }

    @Test
    fun `kotlin source can be loaded from a file`() {
        val file = tmp.newFile("B.kt")
        file.writeText("package p1")
        assertEquals("package p1", SourceFile.kotlin("B.kt", file).contents)
    }

    @Test
    fun `java source trims indentation by default`() {
        val source = SourceFile.java("C.java", "    class C {}")
        assertEquals("class C {}", source.contents)
    }

    @Test
    fun `java source keeps indentation when asked`() {
        val source = SourceFile.java("D.java", "    class D {}", trimIndent = false)
        assertEquals("    class D {}", source.contents)
    }

    @Test
    fun `java source can be loaded from a file`() {
        val file = tmp.newFile("E.java")
        file.writeText("class E {}")
        assertEquals("class E {}", SourceFile.java("E.java", file).contents)
    }

    @Test
    fun `writeToDir creates missing parent directories`() {
        val dir = tmp.newFolder("root")
        val written = SourceFile("nested/deep/F.kt", "package p").writeToDir(dir)
        assertEquals("package p", written.readText())
    }
}
