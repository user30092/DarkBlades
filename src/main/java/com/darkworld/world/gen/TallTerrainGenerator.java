package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.dimension.DarkDimensions;
import com.darkworld.world.tall.TallChunkData;
import com.darkworld.world.tall.TallChunkCapability;
import com.darkworld.world.tall.TallWorldConstants;
import com.darkworld.world.tall.TallLightingEvents;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/**
 * Generates the native 0..383 terrain layer into DarkBlades' per-chunk storage.
 *
 * <p>This intentionally does not write into vanilla Chunk sections. It creates
 * the complete high-world terrain dataset for the custom renderer/access layer.
 * The vanilla terrain remains present until the later Chunk/renderer bridge
 * replaces the legacy 0..255 path.</p>
 */
public final class TallTerrainGenerator implements IWorldGenerator {
    private static final IBlockState BEDROCK = Blocks.BEDROCK.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote) return;
        int dimension = world.provider.getDimension();
        if (!DarkDimensions.isDarkDimension(dimension)) return;

        Chunk chunk = world.getChunk(chunkX, chunkZ);
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) return;

        long seed = world.getSeed() ^ ((long) dimension * 0x9E3779B97F4A7C15L);
        IBlockState rock = baseRock(dimension);
        IBlockState filler = surfaceFiller(dimension);
        IBlockState cap = surfaceCap(dimension);

        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int worldX = (chunkX << 4) + localX;
                int worldZ = (chunkZ << 4) + localZ;
                int surfaceY = surfaceHeight(seed, dimension, worldX, worldZ);
                for (int y = TallWorldConstants.MIN_Y; y <= surfaceY; y++) {
                    IBlockState state;
                    if (y == 0) {
                        state = BEDROCK;
                    } else if (isCave(seed, worldX, y, worldZ, surfaceY)) {
                        continue;
                    } else if (y == surfaceY) {
                        state = cap;
                    } else if (y >= surfaceY - 3) {
                        state = filler;
                    } else {
                        state = rock;
                    }
                    data.getStorage().setBlockState(localX, y, localZ, state);
                }
                // Seed direct skylight in the open column above the generated surface.
                // Cave and lateral propagation are handled by the later lighting engine.
                for (int y = surfaceY + 1; y < TallWorldConstants.MAX_Y_EXCLUSIVE; y++) {
                    data.getStorage().setSkyLight(localX, y, localZ, 15);
                }
                data.getHeightMap().setHeight(localX, localZ, surfaceY + 1);
            }
        }

        Random featureRandom = new Random(seed ^ ((long) chunkX * 0x9E3779B97F4A7C15L)
            ^ ((long) chunkZ * 0xC2B2AE3D27D4EB4FL));
        generateOreVeins(data, featureRandom, dimension, rock.getBlock());
        generateRealmLandmark(data, featureRandom, dimension);

        // Features write in bulk through the section adapter. Reconcile the
        // derived height map after every terrain/ore/landmark mutation so tall
        // structures cannot leave a stale column top in the saved chunk.
        data.rebuildHeightMapFromStorage();

        // One dirty notification per generated chunk rather than one per block.
        data.markDirty();
        TallLightingEvents.scheduleWithNeighbors(world, chunkX, chunkZ);
    }


    private static void generateOreVeins(TallChunkData data, Random random,
                                         int dimension, net.minecraft.block.Block host) {
        IBlockState ore = dimension == DarkDimensions.ABYSS_ID
            ? DarkBlocks.GLOOM_ORE.getDefaultState()
            : dimension == DarkDimensions.ASHEN_ID
                ? DarkBlocks.ASHEN_ORE.getDefaultState()
                : DarkBlocks.FROST_CRYSTAL_ORE.getDefaultState();
        int minY = dimension == DarkDimensions.ABYSS_ID ? 10 : 14;
        int maxY = dimension == DarkDimensions.FORGOTTEN_ID ? 150
            : dimension == DarkDimensions.ASHEN_ID ? 118 : 96;
        for (int vein = 0; vein < 7; vein++) {
            int centerX = 1 + random.nextInt(14);
            int centerZ = 1 + random.nextInt(14);
            int centerY = minY + random.nextInt(maxY - minY);
            int size = 3 + random.nextInt(6);
            for (int step = 0; step < size; step++) {
                int x = centerX + random.nextInt(3) - 1;
                int y = centerY + random.nextInt(3) - 1;
                int z = centerZ + random.nextInt(3) - 1;
                if (x < 0 || x > 15 || z < 0 || z > 15
                    || y < minY || y > maxY) continue;
                if (data.getStorage().getBlockState(x, y, z).getBlock() == host) {
                    data.getStorage().setBlockState(x, y, z, ore);
                }
            }
        }
    }

    private static void generateRealmLandmark(TallChunkData data, Random random, int dimension) {
        if (random.nextInt(100) >= (dimension == DarkDimensions.ABYSS_ID ? 34
            : dimension == DarkDimensions.ASHEN_ID ? 28 : 24)) return;
        int centerX = 5 + random.nextInt(6);
        int centerZ = 5 + random.nextInt(6);
        int groundY = data.getHeightMap().getHeight(centerX, centerZ) - 1;
        if (groundY < 8 || groundY > TallWorldConstants.MAX_Y_EXCLUSIVE - 18) return;

        if (dimension == DarkDimensions.ABYSS_ID) {
            IBlockState pillar = DarkBlocks.DARKSTONE_BRICKS.getDefaultState();
            int[][] corners = {{-2,-2},{-2,2},{2,-2},{2,2}};
            for (int[] corner : corners) {
                int height = 5 + random.nextInt(8);
                for (int y = 1; y <= height; y++) {
                    int x = centerX + corner[0], z = centerZ + corner[1];
                    if (insideChunk(x, z)) data.getStorage().setBlockState(x, groundY + y, z, pillar);
                }
            }
            data.getStorage().setBlockState(centerX, groundY + 1, centerZ,
                DarkBlocks.GLOOM_ORE.getDefaultState());
        } else if (dimension == DarkDimensions.ASHEN_ID) {
            IBlockState brick = DarkBlocks.ASHSTONE_BRICKS.getDefaultState();
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz <= 12) {
                    int x = centerX + dx, z = centerZ + dz;
                    if (insideChunk(x, z)) data.getStorage().setBlockState(x, groundY, z, brick);
                }
            }
            for (int side = -3; side <= 3; side++) {
                int wallHeight = 2 + random.nextInt(4);
                for (int y = 1; y <= wallHeight; y++) {
                    setInChunk(data, centerX + side, groundY + y, centerZ - 3, brick);
                    setInChunk(data, centerX + side, groundY + y, centerZ + 3, brick);
                    if (Math.abs(side) == 3) {
                        setInChunk(data, centerX - 3, groundY + y, centerZ + side, brick);
                        setInChunk(data, centerX + 3, groundY + y, centerZ + side, brick);
                    }
                }
            }
        } else {
            IBlockState brick = DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState();
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 5) {
                    setInChunk(data, centerX + dx, groundY, centerZ + dz, brick);
                }
            }
            IBlockState pillar = DarkBlocks.ANCIENT_STONE.getDefaultState();
            for (int dx : new int[]{-3, 3}) for (int dz : new int[]{-3, 3}) {
                int height = 3 + random.nextInt(7);
                for (int y = 1; y <= height; y++) {
                    setInChunk(data, centerX + dx, groundY + y, centerZ + dz, pillar);
                }
                setInChunk(data, centerX + dx, groundY + height + 1, centerZ + dz,
                    DarkBlocks.CRACKED_ANCIENT_STONE.getDefaultState());
            }
        }
    }

    private static boolean insideChunk(int x, int z) {
        return x >= 0 && x < 16 && z >= 0 && z < 16;
    }

    private static void setInChunk(TallChunkData data, int x, int y, int z, IBlockState state) {
        if (insideChunk(x, z) && y >= TallWorldConstants.MIN_Y
            && y < TallWorldConstants.MAX_Y_EXCLUSIVE) {
            data.getStorage().setBlockState(x, y, z, state);
        }
    }

    private static int surfaceHeight(long seed, int dimension, int x, int z) {
        double broad = noise2(seed, x / 112.0D, z / 112.0D);
        double medium = noise2(seed ^ 0x632BE59BD9B4E019L, x / 43.0D, z / 43.0D);
        double detail = noise2(seed ^ 0x94D049BB133111EBL, x / 17.0D, z / 17.0D);
        double ridge = 1.0D - Math.abs(noise2(seed ^ 0xD1B54A32D192ED03L,
            x / 71.0D, z / 71.0D));

        double height;
        if (dimension == DarkDimensions.ABYSS_ID) {
            height = 112.0D + broad * 25.0D + medium * 17.0D + detail * 5.0D + ridge * 10.0D;
        } else if (dimension == DarkDimensions.ASHEN_ID) {
            height = 139.0D + broad * 31.0D + medium * 21.0D + detail * 6.0D + ridge * 17.0D;
        } else {
            height = 184.0D + broad * 36.0D + medium * 23.0D + detail * 7.0D + ridge * 22.0D;
        }
        return Math.max(24, Math.min(TallWorldConstants.MAX_Y_EXCLUSIVE - 12, (int) Math.round(height)));
    }

    private static boolean isCave(long seed, int x, int y, int z, int surfaceY) {
        if (y < 9 || y > surfaceY - 7) return false;
        double broad = noise3(seed ^ 0xA0761D6478BD642FL,
            x / 29.0D, y / 22.0D, z / 29.0D);
        double detail = noise3(seed ^ 0xE7037ED1A0B428DBL,
            x / 11.0D, y / 9.0D, z / 11.0D);
        return broad > 0.34D && detail > -0.12D;
    }

    private static IBlockState baseRock(int dimension) {
        if (dimension == DarkDimensions.ABYSS_ID) return DarkBlocks.CORRUPTED_STONE.getDefaultState();
        if (dimension == DarkDimensions.ASHEN_ID) return DarkBlocks.ASHSTONE.getDefaultState();
        return DarkBlocks.ANCIENT_STONE.getDefaultState();
    }

    private static IBlockState surfaceFiller(int dimension) {
        if (dimension == DarkDimensions.ABYSS_ID) return DarkBlocks.DARKSTONE.getDefaultState();
        if (dimension == DarkDimensions.ASHEN_ID) return DarkBlocks.ASHSTONE.getDefaultState();
        return DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState();
    }

    private static IBlockState surfaceCap(int dimension) {
        if (dimension == DarkDimensions.ABYSS_ID) return DarkBlocks.DEAD_SOIL.getDefaultState();
        if (dimension == DarkDimensions.ASHEN_ID) return DarkBlocks.ASHSTONE.getDefaultState();
        return DarkBlocks.ROOTBOUND_SOIL.getDefaultState();
    }

    private static double noise2(long seed, double x, double z) {
        int x0 = floor(x), z0 = floor(z);
        double tx = smooth(x - x0), tz = smooth(z - z0);
        double a = lerp(hash2(seed, x0, z0), hash2(seed, x0 + 1, z0), tx);
        double b = lerp(hash2(seed, x0, z0 + 1), hash2(seed, x0 + 1, z0 + 1), tx);
        return lerp(a, b, tz);
    }

    private static double noise3(long seed, double x, double y, double z) {
        int x0 = floor(x), y0 = floor(y), z0 = floor(z);
        double tx = smooth(x - x0), ty = smooth(y - y0), tz = smooth(z - z0);
        double c00 = lerp(hash3(seed, x0, y0, z0), hash3(seed, x0 + 1, y0, z0), tx);
        double c10 = lerp(hash3(seed, x0, y0 + 1, z0), hash3(seed, x0 + 1, y0 + 1, z0), tx);
        double c01 = lerp(hash3(seed, x0, y0, z0 + 1), hash3(seed, x0 + 1, y0, z0 + 1), tx);
        double c11 = lerp(hash3(seed, x0, y0 + 1, z0 + 1), hash3(seed, x0 + 1, y0 + 1, z0 + 1), tx);
        return lerp(lerp(c00, c10, ty), lerp(c01, c11, ty), tz);
    }

    private static double hash2(long seed, int x, int z) {
        long value = seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL);
        return toNoise(value);
    }

    private static double hash3(long seed, int x, int y, int z) {
        long value = seed ^ ((long) x * 0x9E3779B97F4A7C15L)
            ^ ((long) y * 0x165667B19E3779F9L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL);
        return toNoise(value);
    }

    private static double toNoise(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return ((value >>> 11) * 0x1.0p-52D) - 1.0D;
    }

    private static int floor(double value) {
        int integer = (int) value;
        return value < integer ? integer - 1 : integer;
    }

    private static double smooth(double value) {
        return value * value * (3.0D - 2.0D * value);
    }

    private static double lerp(double a, double b, double amount) {
        return a + (b - a) * amount;
    }
}
