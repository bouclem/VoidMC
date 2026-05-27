package com.voidmc.api.v_1_21_11.transform;

import com.voidmc.api.VoidTransformer;
import com.voidmc.util.VoidLogger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * ASM transformer that injects calls to {@link com.voidmc.api.v_1_21_11.hook.EventHooks}
 * into Minecraft 1.21.11 classes.
 *
 * <h2>Targets</h2>
 * <ul>
 *   <li>{@code PlayerList#placeNewPlayer} → {@code onPlayerJoin}</li>
 *   <li>{@code PlayerList#remove}        → {@code onPlayerQuit}</li>
 *   <li>{@code MinecraftServer#tickServer} → {@code onServerTick}</li>
 * </ul>
 *
 * <h2>Notes on signatures</h2>
 * <p>The internal class names below are resolved against the official Mojang
 * mappings for 1.21 — they are stable identifiers and using them here is
 * permitted under Mojang's mapping licence (parsing for processing). Method
 * descriptors are intentionally <em>not</em> hard-pinned: the transformer
 * matches by method name and patches the first method with that name on the
 * target class. This keeps the patcher resilient to minor signature drift
 * within the 1.21.x line.
 *
 * <p>Chat and command routing on 1.21+ flow through {@code Commands#performCommand}
 * and the signed-message system, which are intricate enough that they deserve
 * their own pass. They are intentionally <em>not</em> patched here yet — the
 * {@code onChat}, {@code onPlayerCommand} and {@code onConsoleCommand} hooks
 * are wired and ready for that follow-up. Until then, those events do not
 * fire on 1.21.11.
 */
public final class V_1_21_11_Transformer implements VoidTransformer {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Transform/1.21.11");

    // Internal names — slashes, not dots. Resolved against Mojang 1.21 mappings.
    private static final String PLAYER_LIST       = "net/minecraft/server/players/PlayerList";
    private static final String MINECRAFT_SERVER  = "net/minecraft/server/MinecraftServer";

    // Hook target — emitted by the bytecode we inject.
    private static final String HOOKS = "com/voidmc/api/v_1_21_11/hook/EventHooks";

    @Override
    public byte[] transform(String className, byte[] classBytes) {
        if (className == null) return null;

        if (PLAYER_LIST.equals(className)) {
            return patchPlayerList(classBytes);
        }
        if (MINECRAFT_SERVER.equals(className)) {
            return patchMinecraftServer(classBytes);
        }
        return null;
    }

    // -- PlayerList: join / quit -------------------------------------------

    private byte[] patchPlayerList(byte[] bytes) {
        try {
            ClassReader cr = new ClassReader(bytes);
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                 String signature, String[] exceptions) {
                    MethodVisitor base = super.visitMethod(access, name, descriptor, signature, exceptions);
                    // placeNewPlayer(Connection, ServerPlayer, ...)  — the player is arg index 2
                    // remove(ServerPlayer)                           — the player is arg index 1
                    if ("placeNewPlayer".equals(name)) {
                        return prependStaticHook(base, 2, "onPlayerJoin");
                    }
                    if ("remove".equals(name)) {
                        return prependStaticHook(base, 1, "onPlayerQuit");
                    }
                    return base;
                }
            }, ClassReader.EXPAND_FRAMES);
            LOGGER.info("Patched PlayerList (join/quit hooks).");
            return cw.toByteArray();
        } catch (Throwable t) {
            LOGGER.error("Failed to patch PlayerList", t);
            return null;
        }
    }

    // -- MinecraftServer: tick ---------------------------------------------

    private byte[] patchMinecraftServer(byte[] bytes) {
        try {
            ClassReader cr = new ClassReader(bytes);
            ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                 String signature, String[] exceptions) {
                    MethodVisitor base = super.visitMethod(access, name, descriptor, signature, exceptions);
                    if ("tickServer".equals(name)) {
                        // No arg — just an unconditional INVOKESTATIC on entry.
                        return new MethodVisitor(Opcodes.ASM9, base) {
                            @Override
                            public void visitCode() {
                                super.visitCode();
                                visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, "onServerTick", "()V", false);
                            }
                        };
                    }
                    return base;
                }
            }, ClassReader.EXPAND_FRAMES);
            LOGGER.info("Patched MinecraftServer (tick hook).");
            return cw.toByteArray();
        } catch (Throwable t) {
            LOGGER.error("Failed to patch MinecraftServer", t);
            return null;
        }
    }

    // -- helpers ------------------------------------------------------------

    /**
     * Wraps a {@link MethodVisitor} so that, on entry, it emits:
     * <pre>
     *   ALOAD &lt;localIndex&gt;
     *   INVOKESTATIC EventHooks.&lt;hookName&gt; (Ljava/lang/Object;)V
     * </pre>
     * The argument is treated as {@code java.lang.Object} on the hook side,
     * which lets us avoid hard-coding any Minecraft type in our descriptors.
     */
    private static MethodVisitor prependStaticHook(MethodVisitor base, int localIndex, String hookName) {
        return new MethodVisitor(Opcodes.ASM9, base) {
            @Override
            public void visitCode() {
                super.visitCode();
                visitVarInsn(Opcodes.ALOAD, localIndex);
                visitMethodInsn(Opcodes.INVOKESTATIC, HOOKS, hookName, "(Ljava/lang/Object;)V", false);
            }
        };
    }
}
