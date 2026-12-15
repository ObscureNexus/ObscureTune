package buildlogic

import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

/**
 * navigation3-ui drops z-indices of settled scenes that AnimatedContent can still build transitions for, so
 * NavDisplay's zIndices[key] throws NoSuchElementException. The patch makes the lookup return 0 instead.
 */
object NavDisplayPatch {
    const val PATCHED_VERSION = "1.3.0-alpha04"
    const val TARGET_CLASS_PREFIX = "androidx.navigation3.ui.NavDisplayKt__NavDisplayKt"

    private const val MAP_OWNER = "androidx/collection/MutableObjectFloatMap"
    private const val GET_DESCRIPTOR = "(Ljava/lang/Object;)F"
    private const val GET_OR_DEFAULT_DESCRIPTOR = "(Ljava/lang/Object;F)F"

    private fun isLookup(
        owner: String,
        name: String,
        descriptor: String,
    ): Boolean = owner == MAP_OWNER && name == "get" && descriptor == GET_DESCRIPTOR

    fun classVisitor(next: ClassVisitor): ClassVisitor =
        object : ClassVisitor(Opcodes.ASM9, next) {
            override fun visitMethod(
                access: Int,
                name: String?,
                descriptor: String?,
                signature: String?,
                exceptions: Array<out String>?,
            ): MethodVisitor =
                object : MethodVisitor(Opcodes.ASM9, super.visitMethod(access, name, descriptor, signature, exceptions)) {
                    override fun visitMethodInsn(
                        opcode: Int,
                        owner: String,
                        name: String,
                        descriptor: String,
                        isInterface: Boolean,
                    ) {
                        if (isLookup(owner, name, descriptor)) {
                            super.visitInsn(Opcodes.FCONST_0)
                            super.visitMethodInsn(opcode, owner, "getOrDefault", GET_OR_DEFAULT_DESCRIPTOR, isInterface)
                        } else {
                            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface)
                        }
                    }
                }
        }

    /** Number of call sites [classVisitor] rewrites in the class. */
    fun countTargets(classBytes: ByteArray): Int {
        var count = 0
        val counter =
            object : ClassVisitor(Opcodes.ASM9) {
                override fun visitMethod(
                    access: Int,
                    name: String?,
                    descriptor: String?,
                    signature: String?,
                    exceptions: Array<out String>?,
                ): MethodVisitor =
                    object : MethodVisitor(Opcodes.ASM9) {
                        override fun visitMethodInsn(
                            opcode: Int,
                            owner: String,
                            name: String,
                            descriptor: String,
                            isInterface: Boolean,
                        ) {
                            if (isLookup(owner, name, descriptor)) count++
                        }
                    }
            }
        ClassReader(classBytes).accept(counter, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
        return count
    }

    /** Fails unless [version] is the patched one and [classes] still contain a call site to rewrite. */
    fun verify(
        version: String,
        classes: Sequence<Pair<String, ByteArray>>,
    ) {
        require(version == PATCHED_VERSION) {
            "navigation3-ui $version differs from $PATCHED_VERSION, which NavDisplayZIndexFallback was written for. " +
                "Check whether the library fixed the z-index lookup, then update the patch or remove it."
        }
        val targets =
            classes
                .filter { (name, _) -> name.startsWith(TARGET_CLASS_PREFIX.replace('.', '/')) }
                .sumOf { (_, bytes) -> countTargets(bytes) }
        require(targets > 0) {
            "NavDisplayZIndexFallback found no MutableObjectFloatMap.get call in $TARGET_CLASS_PREFIX* of navigation3-ui $version, " +
                "so the patch would silently do nothing. Check the library bytecode and update or remove the patch."
        }
    }
}
