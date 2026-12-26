package com.darkworld.coremod;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.Type;

/** Dimension-scoped 1.12.2 World/Chunk access transformer. */
public final class TallWorldTransformer implements IClassTransformer {
    private static final String WORLD = "net/minecraft/world/World";
    private static final String CHUNK = "net/minecraft/world/chunk/Chunk";
    private static final String WORLD_SERVER = "net/minecraft/world/WorldServer";
    private static final String POS = "net/minecraft/util/math/BlockPos";
    private static final String STATE = "net/minecraft/block/state/IBlockState";
    private static final String SKY = "net/minecraft/world/EnumSkyBlock";
    private static final String HOOKS = "com/darkworld/coremod/TallWorldHooks";
    private static final String VIEW_FRUSTUM = "net/minecraft/client/renderer/ViewFrustum";
    private static final String RENDER_GLOBAL = "net/minecraft/client/renderer/RenderGlobal";
    private static final String CHUNK_CACHE = "net/minecraft/world/ChunkCache";

    @Override public byte[] transform(String name, String transformedName, byte[] basicClass) {
        boolean worldClass = WORLD.replace('/', '.').equals(transformedName);
        boolean chunkClass = CHUNK.replace('/', '.').equals(transformedName);
        boolean viewFrustumClass = VIEW_FRUSTUM.replace('/', '.').equals(transformedName);
        boolean renderGlobalClass = RENDER_GLOBAL.replace('/', '.').equals(transformedName);
        boolean chunkCacheClass = CHUNK_CACHE.replace('/', '.').equals(transformedName);
        boolean worldServerClass = WORLD_SERVER.replace('/', '.').equals(transformedName);
        if (basicClass == null || (!worldClass && !chunkClass && !viewFrustumClass
            && !renderGlobalClass && !chunkCacheClass && !worldServerClass)) return basicClass;
        try {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode node = new ClassNode(Opcodes.ASM5);
            reader.accept(node, 0);
            boolean changed;
            if (worldClass) changed = patchWorld(node, name);
            else if (chunkClass) changed = patchChunk(node, name);
            else if (viewFrustumClass) changed = patchViewFrustum(node, name);
            else if (renderGlobalClass) changed = patchRenderGlobal(node, name);
            else if (chunkCacheClass) changed = patchChunkCache(node, name);
            else changed = patchWorldServer(node, name);
            if (!changed) return basicClass;
            ClassWriter writer = new ClassWriter(reader,
                ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        } catch (Throwable failure) {
            throw new IllegalStateException("DarkBlades could not safely transform "
                + transformedName + " (" + name + ")", failure);
        }
    }

    private boolean patchWorld(ClassNode node, String owner) {
        requireMethod(node, owner, "isOutsideBuildHeight", "(L" + POS + ";)Z");
        requireMethod(node, owner, "checkLight", "(L" + POS + ";)Z");
        requireMethod(node, owner, "checkLightFor", "(L" + SKY + ";L" + POS + ";)Z");
        requireMethod(node, owner, "getLight", "(L" + POS + ";)I");
        requireMethod(node, owner, "getLight", "(L" + POS + ";Z)I");
        requireMethod(node, owner, "canSeeSky", "(L" + POS + ";)Z");
        requireMethod(node, owner, "getCombinedLight", "(L" + POS + ";I)I");
        requireMethod(node, owner, "getActualHeight", "()I");
        requireMethod(node, owner, "isAreaLoaded", "(IIIIIIZ)Z");
        requireMethod(node, owner, "setBlockState", "(L" + POS + ";L" + STATE + ";I)Z");
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String mapped = mapName(owner, method);
            String desc = mapDesc(method.desc);
            if ("isOutsideBuildHeight".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "isOutsideBuildHeight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("checkLight".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "checkLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("checkLightFor".equals(mapped) && desc.equals("(L" + SKY + ";L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0, 1}, "checkLightFor",
                    "(Lnet/minecraft/world/World;L" + SKY + ";L" + POS + ";)I");
                changed = true;
            } else if ("getLight".equals(mapped) && desc.equals("(L" + POS + ";)I")) {
                injectIntOverride(method, new int[] {0}, "getLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("getLight".equals(mapped) && desc.equals("(L" + POS + ";Z)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getLightWithNeighbors",
                    "(Lnet/minecraft/world/World;L" + POS + ";Z)I");
                changed = true;
            } else if ("canSeeSky".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "canSeeSky",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("getCombinedLight".equals(mapped) && desc.equals("(L" + POS + ";I)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getCombinedLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";I)I");
                changed = true;
            } else if ("getActualHeight".equals(mapped) && desc.equals("()I")) {
                injectIntOverride(method, new int[] {}, "getActualHeight",
                    "(Lnet/minecraft/world/World;)I");
                changed = true;
            } else if ("setBlockState".equals(mapped)
                && desc.equals("(L" + POS + ";L" + STATE + ";I)Z")) {
                injectIntOverride(method, new int[] {0, 1, 2}, "rejectTileEntityPlacement",
                    "(Lnet/minecraft/world/World;L" + POS + ";L" + STATE + ";I)I");
                changed = true;
            } else if ("isAreaLoaded".equals(mapped) && desc.equals("(IIIIIIZ)Z")) {
                if (!replaceWorldHeightConstants(method)) {
                    throw new IllegalStateException("World.isAreaLoaded no longer contains the expected 256-block bound");
                }
                changed = true;
            }
        }
        if (!changed) throw new IllegalStateException("No World methods were patched");
        return changed;
    }

    private boolean patchChunk(ClassNode node, String owner) {
        requireMethod(node, owner, "getBlockState", "(L" + POS + ";)L" + STATE + ";");
        requireMethod(node, owner, "setBlockState", "(L" + POS + ";L" + STATE + ";)L" + STATE + ";");
        requireMethod(node, owner, "getHeightValue", "(II)I");
        requireMethod(node, owner, "getLowestHeight", "()I");
        requireMethod(node, owner, "getPrecipitationHeight", "(L" + POS + ";)L" + POS + ";");
        requireMethod(node, owner, "getLightSubtracted", "(L" + POS + ";I)I");
        requireMethod(node, owner, "canSeeSky", "(L" + POS + ";)Z");
        requireMethod(node, owner, "getTopFilledSegment", "()I");
        requireMethod(node, owner, "isEmptyBetween", "(II)Z");
        requireMethod(node, owner, "enqueueRelightChecks", "()V");
        requireMethod(node, owner, "checkLight", "()V");
        requireMethod(node, owner, "recheckGaps", "(Z)V");
        requireMethod(node, owner, "getLightFor", "(L" + SKY + ";L" + POS + ";)I");
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String mapped = mapName(owner, method);
            String desc = mapDesc(method.desc);
            if ("getBlockState".equals(mapped) && desc.equals("(L" + POS + ";)L" + STATE + ";")) {
                injectObjectOverride(method, new int[] {0}, "getBlockState",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";)L" + STATE + ";");
                changed = true;
            } else if ("setBlockState".equals(mapped)
                && desc.equals("(L" + POS + ";L" + STATE + ";)L" + STATE + ";")) {
                injectObjectOverride(method, new int[] {0, 1}, "setBlockState",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";L" + STATE + ";)L" + STATE + ";");
                changed = true;
            } else if ("getHeightValue".equals(mapped) && desc.equals("(II)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getHeightValue",
                    "(Lnet/minecraft/world/chunk/Chunk;II)I");
                changed = true;
            } else if ("getLowestHeight".equals(mapped) && desc.equals("()I")) {
                injectIntOverride(method, new int[] {}, "getLowestHeight",
                    "(Lnet/minecraft/world/chunk/Chunk;)I");
                changed = true;
            } else if ("getPrecipitationHeight".equals(mapped)
                && desc.equals("(L" + POS + ";)L" + POS + ";")) {
                injectObjectOverride(method, new int[] {0}, "getPrecipitationHeight",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";)L" + POS + ";");
                changed = true;
            } else if ("getLightSubtracted".equals(mapped) && desc.equals("(L" + POS + ";I)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getChunkLightSubtracted",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";I)I");
                changed = true;
            } else if ("canSeeSky".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "canChunkSeeSky",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";)I");
                changed = true;
            } else if ("getTopFilledSegment".equals(mapped) && desc.equals("()I")) {
                injectIntOverride(method, new int[] {}, "getTopFilledSegment",
                    "(Lnet/minecraft/world/chunk/Chunk;)I");
                changed = true;
            } else if ("isEmptyBetween".equals(mapped) && desc.equals("(II)Z")) {
                injectIntOverride(method, new int[] {0, 1}, "isEmptyBetween",
                    "(Lnet/minecraft/world/chunk/Chunk;II)I");
                changed = true;
            } else if ("enqueueRelightChecks".equals(mapped) && desc.equals("()V")) {
                injectVoidGuard(method, "skipVanillaRelightChecks");
                changed = true;
            } else if ("checkLight".equals(mapped) && desc.equals("()V")) {
                injectVoidGuard(method, "handleTallChunkLightPopulation");
                changed = true;
            } else if ("recheckGaps".equals(mapped) && desc.equals("(Z)V")) {
                injectVoidGuard(method, "skipVanillaRelightChecks");
                changed = true;
            } else if ("getLightFor".equals(mapped) && desc.equals("(L" + SKY + ";L" + POS + ";)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getChunkLightFor",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + SKY + ";L" + POS + ";)I");
                changed = true;
            }
        }
        changed |= patchChunkEntityLists(node, owner);
        if (!changed) throw new IllegalStateException("No Chunk methods were patched");
        return changed;
    }



    private boolean patchChunkEntityLists(ClassNode node, String owner) {
        String constructorDesc = "(L" + WORLD + ";II)V";
        requireMethod(node, owner, "<init>", constructorDesc);
        FieldNode worldField = findField(node, owner, "world");
        FieldNode entityListsField = findField(node, owner, "entityLists");
        if (worldField == null || entityListsField == null) {
            throw new IllegalStateException("Chunk world/entityLists fields were not found");
        }
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (!"<init>".equals(method.name) || !constructorDesc.equals(mapDesc(method.desc))) continue;
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn.getOpcode() != Opcodes.RETURN) continue;
                InsnList code = new InsnList();
                LabelNode vanilla = new LabelNode();
                LabelNode done = new LabelNode();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, worldField.name, worldField.desc));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getEntitySectionCount",
                    "(Lnet/minecraft/world/World;)I", false));
                code.add(new InsnNode(Opcodes.DUP));
                code.add(new InsnNode(Opcodes.ICONST_M1));
                code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, vanilla));
                code.add(new InsnNode(Opcodes.POP));
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new FieldInsnNode(Opcodes.GETFIELD, node.name,
                    entityListsField.name, entityListsField.desc));
                code.add(new IntInsnNode(Opcodes.BIPUSH, 24));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "java/util/Arrays", "copyOf",
                    "([Ljava/lang/Object;I)[Ljava/lang/Object;", false));
                code.add(new org.objectweb.asm.tree.TypeInsnNode(Opcodes.CHECKCAST,
                    entityListsField.desc));
                code.add(new FieldInsnNode(Opcodes.PUTFIELD, node.name,
                    entityListsField.name, entityListsField.desc));
                code.add(new IntInsnNode(Opcodes.BIPUSH, 16));
                code.add(new VarInsnNode(Opcodes.ISTORE, 4));
                LabelNode loop = new LabelNode();
                LabelNode loopEnd = new LabelNode();
                code.add(loop);
                code.add(new VarInsnNode(Opcodes.ILOAD, 4));
                code.add(new IntInsnNode(Opcodes.BIPUSH, 24));
                code.add(new JumpInsnNode(Opcodes.IF_ICMPGE, loopEnd));
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new FieldInsnNode(Opcodes.GETFIELD, node.name,
                    entityListsField.name, entityListsField.desc));
                code.add(new VarInsnNode(Opcodes.ILOAD, 4));
                code.add(new org.objectweb.asm.tree.TypeInsnNode(Opcodes.NEW,
                    "net/minecraft/util/ClassInheritanceMultiMap"));
                code.add(new InsnNode(Opcodes.DUP));
                code.add(new org.objectweb.asm.tree.LdcInsnNode(Type.getType("Lnet/minecraft/entity/Entity;")));
                code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,
                    "net/minecraft/util/ClassInheritanceMultiMap", "<init>",
                    "(Ljava/lang/Class;)V", false));
                code.add(new InsnNode(Opcodes.AASTORE));
                code.add(new org.objectweb.asm.tree.IincInsnNode(4, 1));
                code.add(new JumpInsnNode(Opcodes.GOTO, loop));
                code.add(loopEnd);
                code.add(new JumpInsnNode(Opcodes.GOTO, done));
                code.add(vanilla);
                code.add(new InsnNode(Opcodes.POP));
                code.add(done);
                method.instructions.insertBefore(insn, code);
                changed = true;
                break;
            }
        }
        if (!changed) throw new IllegalStateException("Chunk base constructor entity section expansion failed");
        return true;
    }


    private boolean patchWorldServer(ClassNode node, String owner) {
        requireMethod(node, owner, "updateBlocks", "()V");
        boolean changed = false;
        String expectedDesc = "()[Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;";
        for (MethodNode method : node.methods) {
            if (!"updateBlocks".equals(mapName(owner, method)) || !"()V".equals(mapDesc(method.desc))) continue;
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (!(insn instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) insn;
                String mappedOwner = FMLDeobfuscatingRemapper.INSTANCE.map(call.owner);
                String mappedName = FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(
                    call.owner, call.name, call.desc);
                String mappedDesc = mapDesc(call.desc);
                if (CHUNK.equals(mappedOwner) && "getBlockStorageArray".equals(mappedName)
                    && expectedDesc.equals(mappedDesc)) {
                    call.setOpcode(Opcodes.INVOKESTATIC);
                    call.owner = HOOKS;
                    call.name = "getTickStorageArray";
                    call.desc = "(L" + CHUNK + ";" + expectedDesc.substring(1);
                    call.itf = false;
                    changed = true;
                }
            }
        }
        if (!changed) throw new IllegalStateException("WorldServer.updateBlocks random-tick section source was not patched");
        return true;
    }

    private static void injectVoidGuard(MethodNode method, String hook) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook,
            "(L" + CHUNK + ";)Z", false));
        code.add(new JumpInsnNode(Opcodes.IFEQ, fallback));
        code.add(new InsnNode(Opcodes.RETURN));
        code.add(fallback);
        method.instructions.insert(code);
    }

    private boolean patchViewFrustum(ClassNode node, String owner) {
        requireMethod(node, owner, "setCountChunksXYZ", "(I)V");
        FieldNode worldField = findField(node, owner, "world");
        FieldNode countYField = findField(node, owner, "countChunksY");
        if (worldField == null || countYField == null) {
            throw new IllegalStateException("ViewFrustum fields world/countChunksY were not found");
        }
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (!"setCountChunksXYZ".equals(mapName(owner, method))
                || !"(I)V".equals(mapDesc(method.desc))) continue;
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (!(insn instanceof FieldInsnNode) || insn.getOpcode() != Opcodes.PUTFIELD) continue;
                FieldInsnNode field = (FieldInsnNode) insn;
                if (!"countChunksY".equals(FMLDeobfuscatingRemapper.INSTANCE.mapFieldName(
                    owner.replace('.', '/'), field.name, field.desc))) continue;
                InsnList code = new InsnList();
                LabelNode fallback = new LabelNode();
                LabelNode done = new LabelNode();
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, worldField.name, worldField.desc));
                code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getVerticalRenderSectionCount",
                    "(Lnet/minecraft/world/World;)I", false));
                code.add(new InsnNode(Opcodes.DUP));
                code.add(new InsnNode(Opcodes.ICONST_M1));
                code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, fallback));
                code.add(new VarInsnNode(Opcodes.ALOAD, 0));
                code.add(new InsnNode(Opcodes.SWAP));
                code.add(new FieldInsnNode(Opcodes.PUTFIELD, node.name, countYField.name, countYField.desc));
                code.add(new JumpInsnNode(Opcodes.GOTO, done));
                code.add(fallback);
                code.add(new InsnNode(Opcodes.POP));
                code.add(done);
                method.instructions.insert(insn, code);
                changed = true;
                break;
            }
        }
        if (!changed) throw new IllegalStateException("ViewFrustum.setCountChunksXYZ was not patched");
        return changed;
    }

    private boolean patchRenderGlobal(ClassNode node, String owner) {
        FieldNode worldField = findField(node, owner, "world");
        if (worldField == null) throw new IllegalStateException("RenderGlobal.world field was not found");
        requireMethod(node, owner, "getRenderChunkOffset",
            "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/client/renderer/chunk/RenderChunk;");
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (!"getRenderChunkOffset".equals(mapName(owner, method))) continue;
            changed |= replaceHeightConstants(method, node.name, worldField);
        }
        if (!changed) throw new IllegalStateException("RenderGlobal.getRenderChunkOffset was not patched");
        return changed;
    }

    private boolean patchChunkCache(ClassNode node, String owner) {
        FieldNode worldField = findField(node, owner, "world");
        if (worldField == null) throw new IllegalStateException("ChunkCache.world field was not found");
        requireMethod(node, owner, "getBlockState", "(L" + POS + ";)L" + STATE + ";");
        requireMethod(node, owner, "getLightForExt", "(L" + SKY + ";L" + POS + ";)I");
        requireMethod(node, owner, "getLightFor", "(L" + SKY + ";L" + POS + ";)I");
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String mapped = mapName(owner, method);
            String desc = mapDesc(method.desc);
            if ("getBlockState".equals(mapped) && desc.equals("(L" + POS + ";)L" + STATE + ";")) {
                injectChunkCacheObjectOverride(method, node.name, worldField);
                if (!replaceHeightConstants(method, node.name, worldField)) {
                    throw new IllegalStateException("ChunkCache.getBlockState height bound was not patched");
                }
                changed = true;
            } else if ("getLightForExt".equals(mapped)
                && desc.equals("(L" + SKY + ";L" + POS + ";)I")) {
                injectChunkCacheLightOverride(method, node.name, worldField, "getLightForExt");
                if (!replaceHeightConstants(method, node.name, worldField)) {
                    throw new IllegalStateException("ChunkCache.getLightForExt height bound was not patched");
                }
                changed = true;
            } else if ("getLightFor".equals(mapped)
                && desc.equals("(L" + SKY + ";L" + POS + ";)I")) {
                injectChunkCacheLightOverride(method, node.name, worldField, "getLightFor");
                if (!replaceHeightConstants(method, node.name, worldField)) {
                    throw new IllegalStateException("ChunkCache.getLightFor height bound was not patched");
                }
                changed = true;
            }
        }
        if (!changed) throw new IllegalStateException("ChunkCache methods were not patched");
        return changed;
    }

    private static void requireMethod(ClassNode node, String owner, String mappedName, String mappedDesc) {
        for (MethodNode method : node.methods) {
            if (mappedName.equals(mapName(owner, method)) && mappedDesc.equals(mapDesc(method.desc))) return;
        }
        throw new IllegalStateException("Missing required 1.12.2 target method "
            + owner + "." + mappedName + mappedDesc);
    }

    private static FieldNode findField(ClassNode node, String owner, String mappedName) {
        for (FieldNode field : node.fields) {
            if (mappedName.equals(FMLDeobfuscatingRemapper.INSTANCE.mapFieldName(
                owner.replace('.', '/'), field.name, field.desc))) return field;
        }
        return null;
    }

    private static boolean replaceHeightConstants(MethodNode method, String owner, FieldNode worldField) {
        boolean changed = false;
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; ) {
            AbstractInsnNode next = insn.getNext();
            if (insn instanceof IntInsnNode && ((IntInsnNode) insn).operand == 256) {
                InsnList replacement = new InsnList();
                replacement.add(new VarInsnNode(Opcodes.ALOAD, 0));
                replacement.add(new FieldInsnNode(Opcodes.GETFIELD, owner, worldField.name, worldField.desc));
                replacement.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getVerticalBuildHeight",
                    "(Lnet/minecraft/world/World;)I", false));
                method.instructions.insertBefore(insn, replacement);
                method.instructions.remove(insn);
                changed = true;
            }
            insn = next;
        }
        return changed;
    }

    private static void injectChunkCacheObjectOverride(MethodNode method, String owner, FieldNode worldField) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, owner, worldField.name, worldField.desc));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getWorldBlockState",
            "(Lnet/minecraft/world/World;L" + POS + ";)L" + STATE + ";", false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new JumpInsnNode(Opcodes.IFNULL, fallback));
        code.add(new InsnNode(Opcodes.ARETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }

    private static void injectChunkCacheLightOverride(MethodNode method, String owner,
                                                      FieldNode worldField, String hook) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, owner, worldField.name, worldField.desc));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new VarInsnNode(Opcodes.ALOAD, 2));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook,
            "(Lnet/minecraft/world/World;L" + SKY + ";L" + POS + ";)I", false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new InsnNode(Opcodes.ICONST_M1));
        code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, fallback));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }

    private static String mapName(String owner, MethodNode method) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(
            owner.replace('.', '/'), method.name, method.desc);
    }
    private static String mapDesc(String desc) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(desc);
    }

    private static void injectObjectOverride(MethodNode method, int[] args,
                                             String hook, String descriptor) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (int i = 0; i < args.length; i++) code.add(new VarInsnNode(Opcodes.ALOAD, args[i] + 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook, descriptor, false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new JumpInsnNode(Opcodes.IFNULL, fallback));
        code.add(new InsnNode(Opcodes.ARETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }

    /** Hook returns -1 to continue vanilla, otherwise the integer/boolean result. */
    private static void injectIntOverride(MethodNode method, int[] args,
                                          String hook, String descriptor) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (int i = 0; i < args.length; i++) {
            int local = args[i] + 1;
            Type[] hookArguments = Type.getArgumentTypes(descriptor);
            int sort = hookArguments[i + 1].getSort();
            int opcode = (sort == Type.INT || sort == Type.BOOLEAN || sort == Type.BYTE
                || sort == Type.CHAR || sort == Type.SHORT) ? Opcodes.ILOAD : Opcodes.ALOAD;
            code.add(new VarInsnNode(opcode, local));
        }
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook, descriptor, false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new InsnNode(Opcodes.ICONST_M1));
        code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, fallback));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }


    private static boolean replaceWorldHeightConstants(MethodNode method) {
        boolean changed = false;
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; ) {
            AbstractInsnNode next = insn.getNext();
            if (insn instanceof IntInsnNode && ((IntInsnNode) insn).operand == 256) {
                InsnList replacement = new InsnList();
                replacement.add(new VarInsnNode(Opcodes.ALOAD, 0));
                replacement.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getVerticalBuildHeight",
                    "(Lnet/minecraft/world/World;)I", false));
                method.instructions.insertBefore(insn, replacement);
                method.instructions.remove(insn);
                changed = true;
            }
            insn = next;
        }
        return changed;
    }

    private static boolean expandAreaLoadedHeight(MethodNode method) {
        boolean changed = false;
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof IntInsnNode && ((IntInsnNode) insn).operand == 256) {
                ((IntInsnNode) insn).operand = 384;
                changed = true;
            }
        }
        return changed;
    }
}
