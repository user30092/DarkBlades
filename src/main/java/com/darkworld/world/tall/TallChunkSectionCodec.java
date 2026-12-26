package com.darkworld.world.tall;

import java.util.HashMap;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Versioned, registry-name-based palette codec for one 16x16x16 section.
 *
 * <p>Block states are encoded with Minecraft's NBTUtil rather than transient
 * numeric state IDs. Decode is bounded and validates every palette reference
 * and light-array length before returning a live section.</p>
 */
public final class TallChunkSectionCodec {
    public static final int CODEC_VERSION = 1;
    private static final int BLOCK_COUNT = 16 * 16 * 16;
    private static final int LIGHT_BYTES = BLOCK_COUNT / 2;

    private TallChunkSectionCodec() { }

    public static NBTTagCompound encode(int sectionIndex, ExtendedBlockStorage section,
                                        boolean hasSkyLight) {
        if (section == null) throw new IllegalArgumentException("Section cannot be null");
        int baseY = TallWorldHeight.sectionBaseY(sectionIndex);
        if (section.getYLocation() != baseY) {
            throw new IllegalArgumentException("Section base Y mismatch: expected "
                + baseY + ", got " + section.getYLocation());
        }

        Map<IBlockState, Integer> paletteIds = new HashMap<IBlockState, Integer>();
        NBTTagList palette = new NBTTagList();
        int[] blockIndices = new int[BLOCK_COUNT];

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    IBlockState state = section.get(x, y, z);
                    Integer paletteIndex = paletteIds.get(state);
                    if (paletteIndex == null) {
                        paletteIndex = palette.tagCount();
                        paletteIds.put(state, paletteIndex);
                        palette.appendTag(NBTUtil.writeBlockState(new NBTTagCompound(), state));
                    }
                    blockIndices[index(x, y, z)] = paletteIndex;
                }
            }
        }

        NBTTagCompound encoded = new NBTTagCompound();
        encoded.setInteger("CodecVersion", CODEC_VERSION);
        encoded.setInteger("SectionIndex", sectionIndex);
        encoded.setTag("Palette", palette);
        encoded.setIntArray("BlockIndices", blockIndices);

        byte[] blockLight = section.getBlockLight().getData();
        requireLightArray(blockLight, "block");
        encoded.setByteArray("BlockLight", blockLight.clone());

        byte[] skyLight = null;
        if (hasSkyLight) {
            skyLight = section.getSkyLight().getData();
            requireLightArray(skyLight, "sky");
            encoded.setByteArray("SkyLight", skyLight.clone());
        }
        encoded.setLong("Checksum", checksum(palette, blockIndices, blockLight, skyLight));
        return encoded;
    }

    public static ExtendedBlockStorage decode(NBTTagCompound encoded, int expectedSectionIndex,
                                               boolean hasSkyLight) {
        if (encoded == null) throw new IllegalArgumentException("Encoded section cannot be null");
        if (encoded.getInteger("CodecVersion") != CODEC_VERSION
            || encoded.getInteger("SectionIndex") != expectedSectionIndex) {
            throw new IllegalArgumentException("Unsupported section codec or mismatched section index");
        }

        NBTTagList paletteTag = encoded.getTagList("Palette", 10);
        int paletteSize = paletteTag.tagCount();
        if (paletteSize < 1 || paletteSize > BLOCK_COUNT) {
            throw new IllegalArgumentException("Invalid section palette size: " + paletteSize);
        }

        IBlockState[] palette = new IBlockState[paletteSize];
        for (int i = 0; i < paletteSize; i++) {
            NBTTagCompound stateTag = paletteTag.getCompoundTagAt(i);
            if (!stateTag.hasKey("Name", 8)) {
                throw new IllegalArgumentException("Palette entry " + i + " has no block registry name");
            }
            ResourceLocation blockName;
            try {
                blockName = new ResourceLocation(stateTag.getString("Name"));
            } catch (RuntimeException invalidName) {
                throw new IllegalArgumentException("Invalid block registry name in palette entry " + i,
                    invalidName);
            }
            if (!Block.REGISTRY.containsKey(blockName)) {
                throw new IllegalArgumentException("Missing block registry entry: " + blockName);
            }
            IBlockState state = NBTUtil.readBlockState(stateTag);
            if (state == null) {
                throw new IllegalArgumentException("Unknown block state in palette entry " + i);
            }
            NBTTagCompound normalizedState = NBTUtil.writeBlockState(new NBTTagCompound(), state);
            if (!NBTUtil.areNBTEquals(stateTag, normalizedState, true)) {
                throw new IllegalArgumentException("Block state properties could not be restored exactly for "
                    + blockName);
            }
            palette[i] = state;
        }

        int[] blockIndices = encoded.getIntArray("BlockIndices");
        if (blockIndices.length != BLOCK_COUNT) {
            throw new IllegalArgumentException("Expected " + BLOCK_COUNT
                + " block indices, got " + blockIndices.length);
        }
        for (int i = 0; i < blockIndices.length; i++) {
            if (blockIndices[i] < 0 || blockIndices[i] >= paletteSize) {
                throw new IllegalArgumentException("Palette index out of bounds at block "
                    + i + ": " + blockIndices[i]);
            }
        }

        byte[] blockLight = encoded.getByteArray("BlockLight");
        requireLightArray(blockLight, "block");
        byte[] skyLight = hasSkyLight ? encoded.getByteArray("SkyLight") : null;
        if (hasSkyLight) requireLightArray(skyLight, "sky");
        else if (encoded.hasKey("SkyLight", 7) && encoded.getByteArray("SkyLight").length != 0) {
            throw new IllegalArgumentException("Skylight data present in a dimension without skylight");
        }
        if (!encoded.hasKey("Checksum", 4)
            || encoded.getLong("Checksum") != checksum(paletteTag, blockIndices, blockLight, skyLight)) {
            throw new IllegalArgumentException("Tall section checksum mismatch");
        }

        ExtendedBlockStorage section = new ExtendedBlockStorage(
            TallWorldHeight.sectionBaseY(expectedSectionIndex), hasSkyLight);
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    IBlockState state = palette[blockIndices[index(x, y, z)]];
                    if (state.getBlock() != Blocks.AIR) section.set(x, y, z, state);
                }
            }
        }
        section.setBlockLight(new NibbleArray(blockLight.clone()));
        if (hasSkyLight) section.setSkyLight(new NibbleArray(skyLight.clone()));
        section.recalculateRefCounts();
        return section;
    }

    private static long checksum(NBTTagList palette, int[] indices,
                                 byte[] blockLight, byte[] skyLight) {
        CRC32 crc = new CRC32();
        for (int i = 0; i < palette.tagCount(); i++) {
            byte[] state = palette.getCompoundTagAt(i).toString().getBytes(StandardCharsets.UTF_8);
            crc.update(state, 0, state.length);
        }
        for (int value : indices) {
            crc.update(value & 0xFF);
            crc.update((value >>> 8) & 0xFF);
            crc.update((value >>> 16) & 0xFF);
            crc.update((value >>> 24) & 0xFF);
        }
        crc.update(blockLight, 0, blockLight.length);
        if (skyLight != null) crc.update(skyLight, 0, skyLight.length);
        return crc.getValue();
    }

    private static int index(int x, int y, int z) {
        return y << 8 | z << 4 | x;
    }

    private static void requireLightArray(byte[] data, String kind) {
        if (data == null || data.length != LIGHT_BYTES) {
            throw new IllegalArgumentException("Invalid " + kind + "-light array length; expected "
                + LIGHT_BYTES + " bytes");
        }
    }
}
