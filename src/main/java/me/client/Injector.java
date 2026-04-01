package me.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class Injector {
    
    public static void main(String[] args) throws IOException {
        // Gradle puts the compiled JAR here by default
        File inputJar = new File("build/libs/app.jar"); 
        File outputJar = new File("build/libs/InjectedGame.jar");
        
        if (!inputJar.exists()) {
            System.out.println("Could not find " + inputJar.getPath() + ". Did you run the Gradle build?");
            return;
        }

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(inputJar));
             ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputJar))) {
             
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                zos.putNextEntry(new ZipEntry(entry.getName()));
                byte[] classBytes = zis.readAllBytes();
                
                // If it's the game engine, intercept and modify the bytecode
                if (entry.getName().equals("me/game/TargetApp.class")) {
                    System.out.println("Found TargetApp! Injecting ASM hooks...");
                    classBytes = injectBytecode(classBytes);
                }
                
                zos.write(classBytes);
                zos.closeEntry();
            }
        }
        System.out.println("Finished! Output saved to: " + outputJar.getPath());
    }

    private static byte[] injectBytecode(byte[] classBytes) {
        ClassReader reader = new ClassReader(classBytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        ClassVisitor visitor = new CustomClassVisitor(writer);
        
        reader.accept(visitor, 0);
        return writer.toByteArray();
    }

    static class CustomClassVisitor extends ClassVisitor {
        public CustomClassVisitor(ClassVisitor cv) { super(Opcodes.ASM9, cv); }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
            
            // Search for the updateHealth method that returns void "()V"
            if (name.equals("updateHealth") && descriptor.equals("()V")) {
                System.out.println(" -> Found updateHealth() method.");
                return new CustomMethodVisitor(mv);
            }
            return mv;
        }
    }

    static class CustomMethodVisitor extends MethodVisitor {
        public CustomMethodVisitor(MethodVisitor mv) { super(Opcodes.ASM9, mv); }

        @Override
        public void visitCode() {
            super.visitCode();
            System.out.println(" -> Injecting INVOKESTATIC instruction.");
            // INJECT: Call our custom hook
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, "me/client/ClientHook", "onHealthTick", "()V", false);
        }
    }
}