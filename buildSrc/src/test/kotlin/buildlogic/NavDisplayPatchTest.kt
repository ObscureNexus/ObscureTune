package buildlogic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes

class NavDisplayPatchTest {
    private val classPath = "androidx/navigation3/ui/NavDisplayKt__NavDisplayKt"

    private fun classWith(
        owner: String,
        name: String,
        descriptor: String,
    ): ByteArray {
        val writer = ClassWriter(ClassWriter.COMPUTE_MAXS or ClassWriter.COMPUTE_FRAMES)
        writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, classPath, null, "java/lang/Object", null)
        val method = writer.visitMethod(Opcodes.ACC_PUBLIC or Opcodes.ACC_STATIC, "lookup", "(L$owner;)F", null, null)
        method.visitCode()
        method.visitVarInsn(Opcodes.ALOAD, 0)
        method.visitInsn(Opcodes.ACONST_NULL)
        method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, owner, name, descriptor, false)
        method.visitInsn(Opcodes.FRETURN)
        method.visitMaxs(0, 0)
        method.visitEnd()
        writer.visitEnd()
        return writer.toByteArray()
    }

    private val lookup = classWith("androidx/collection/MutableObjectFloatMap", "get", "(Ljava/lang/Object;)F")

    @Test
    fun rewritesTheLookupToAFallbackOfZero() {
        val writer = ClassWriter(0)
        ClassReader(lookup).accept(NavDisplayPatch.classVisitor(writer), 0)
        val patched = writer.toByteArray()
        assertEquals(1, NavDisplayPatch.countTargets(lookup))
        assertEquals(0, NavDisplayPatch.countTargets(patched))
    }

    @Test
    fun rejectsAnotherLibraryVersion() {
        val error =
            assertThrows(IllegalArgumentException::class.java) {
                NavDisplayPatch.verify("1.3.0-alpha05", sequenceOf(classPath to lookup))
            }
        assertEquals(true, error.message!!.contains("1.3.0-alpha05"))
    }

    @Test
    fun rejectsALibraryWithoutTheLookup() {
        val other = classWith("androidx/collection/MutableObjectFloatMap", "getOrDefault", "(Ljava/lang/Object;F)F")
        assertThrows(IllegalArgumentException::class.java) {
            NavDisplayPatch.verify(NavDisplayPatch.PATCHED_VERSION, sequenceOf(classPath to other))
        }
    }

    @Test
    fun acceptsThePatchedVersionWithTheLookup() {
        NavDisplayPatch.verify(NavDisplayPatch.PATCHED_VERSION, sequenceOf(classPath to lookup))
    }
}
