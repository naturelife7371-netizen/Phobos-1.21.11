package me.earth.earthhack.installer.srg2notch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

/**
 * Compat-local replacement for the archive's
 * {@code me.earth.earthhack.impl.core.util.AsmUtil}.
 * Only {@link #read(byte[], int...)} and {@link #write(ClassNode, int...)}
 * are needed by {@link ASMRemapper}.
 */
public class AsmUtilCompat
{
    public static ClassNode read(byte[] clazz, int...flags)
    {
        ClassNode result = new ClassNode(Opcodes.ASM9);
        ClassReader reader = new ClassReader(clazz);
        reader.accept(result, toFlag(flags));

        return result;
    }

    public static byte[] write(ClassNode classNode, int...flags)
    {
        ClassWriter writer = new ClassWriter(toFlag(flags));
        classNode.accept(writer);

        return writer.toByteArray();
    }

    private static int toFlag(int...flags)
    {
        int flag = 0;
        for (int f : flags)
        {
            flag |= f;
        }

        return flag;
    }

}
