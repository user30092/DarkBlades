package com.darkworld.world.settlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

/** Persistent server-side registry and discovery state for generated settlements. */
public final class SettlementMapData extends WorldSavedData {
    public static final String DATA_NAME = "dark_settlement_map";
    private static final int DATA_VERSION = 1;
    private static final int MAX_SETTLEMENTS = 8192;
    private static final double DISCOVERY_RADIUS_SQ = 96.0D * 96.0D;
    private static final double NEIGHBOR_REVEAL_RADIUS_SQ = 768.0D * 768.0D;
    private final List<Settlement> settlements = new ArrayList<Settlement>();

    public SettlementMapData(String name) { super(name); }

    public static SettlementMapData get(World world) {
        if (world == null || world.isRemote || world.getMinecraftServer() == null) return null;
        WorldServer overworld = world.getMinecraftServer().getWorld(0);
        if (overworld == null) return null;
        MapStorage storage = overworld.getPerWorldStorage();
        SettlementMapData data = (SettlementMapData) storage.getOrLoadData(
            SettlementMapData.class, DATA_NAME);
        if (data == null) {
            data = new SettlementMapData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    /** Called only after a settlement has been successfully generated. */
    public synchronized void register(World world, int centerX, int centerZ, String region) {
        if (world == null || world.isRemote || settlements.size() >= MAX_SETTLEMENTS) return;
        int dimension = world.provider.getDimension();
        if (find(dimension, centerX, centerZ) != null) return;
        long seed = world.getSeed() ^ (((long) centerX) * 341873128712L)
            ^ (((long) centerZ) * 132897987541L) ^ 0x5DEECE66DL;
        String name = createUniqueName(createName(new Random(seed), region), namesInDimension(dimension));
        settlements.add(new Settlement(dimension, centerX, centerZ, name, region, false));
        markDirty();
    }

    /** Compatibility helper for callers that only need the discovery state. */
    public synchronized boolean discoverAt(World world, BlockPos playerPos) {
        return discoverAtWithName(world, playerPos) != null;
    }

    /** Discovers the reached settlement, charts known neighbors and returns its name once. */
    public synchronized String discoverAtWithName(World world, BlockPos playerPos) {
        if (world == null || playerPos == null || world.isRemote) return null;
        int dimension = world.provider.getDimension();
        Settlement closest = null;
        double closestDistance = DISCOVERY_RADIUS_SQ;
        for (Settlement settlement : settlements) {
            if (settlement.dimension != dimension || settlement.discovered) continue;
            double dx = settlement.x - playerPos.getX();
            double dz = settlement.z - playerPos.getZ();
            double distance = dx * dx + dz * dz;
            if (distance <= closestDistance) {
                closestDistance = distance;
                closest = settlement;
            }
        }
        if (closest == null) return null;
        boolean changed = false;
        for (Settlement settlement : settlements) {
            if (settlement.dimension != dimension || settlement.discovered) continue;
            double dx = settlement.x - closest.x;
            double dz = settlement.z - closest.z;
            if (dx * dx + dz * dz <= NEIGHBOR_REVEAL_RADIUS_SQ) {
                settlement.discovered = true;
                changed = true;
            }
        }
        if (changed) markDirty();
        return changed ? closest.name : null;
    }

    public synchronized NBTTagCompound createClientSnapshot(int dimension, int playerX, int playerZ) {
        NBTTagCompound root = new NBTTagCompound();
        root.setInteger("Dimension", dimension);
        root.setInteger("PlayerX", playerX);
        root.setInteger("PlayerZ", playerZ);
        NBTTagList list = new NBTTagList();
        List<Settlement> visible = new ArrayList<Settlement>();
        final int mapRadius = 4096;
        final long radiusSquared = (long) mapRadius * mapRadius;
        for (Settlement settlement : settlements) {
            if (!settlement.discovered || settlement.dimension != dimension) continue;
            long dx = (long) settlement.x - playerX;
            long dz = (long) settlement.z - playerZ;
            if (dx * dx + dz * dz <= radiusSquared) visible.add(settlement);
        }
        Collections.sort(visible, new Comparator<Settlement>() {
            @Override public int compare(Settlement a, Settlement b) {
                long adx = (long) a.x - playerX, adz = (long) a.z - playerZ;
                long bdx = (long) b.x - playerX, bdz = (long) b.z - playerZ;
                return Long.compare(adx * adx + adz * adz, bdx * bdx + bdz * bdz);
            }
        });
        // Keep the packet and client rendering bounded even in heavily explored worlds.
        for (int i = 0; i < visible.size() && i < 256; i++) {
            Settlement settlement = visible.get(i);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("X", settlement.x);
            tag.setInteger("Z", settlement.z);
            tag.setString("Name", settlement.name);
            tag.setString("Region", settlement.region);
            list.appendTag(tag);
        }
        root.setTag("Settlements", list);
        return root;
    }

    public synchronized int getRegisteredCount() { return settlements.size(); }
    public synchronized int getDiscoveredCount(int dimension) {
        int count = 0;
        for (Settlement settlement : settlements)
            if (settlement.dimension == dimension && settlement.discovered) count++;
        return count;
    }

    private List<String> namesInDimension(int dimension) {
        List<String> names = new ArrayList<String>();
        for (Settlement settlement : settlements)
            if (settlement.dimension == dimension) names.add(settlement.name);
        return names;
    }

    /** Adds a stable ordinal suffix when generated or legacy names collide in one dimension. */
    static String createUniqueName(String candidate, List<String> existingNames) {
        if (candidate == null || candidate.isEmpty()) candidate = "Unknown";
        Set<String> normalized = new HashSet<String>();
        if (existingNames != null) {
            for (String name : existingNames)
                if (name != null) normalized.add(name.toLowerCase(Locale.ROOT));
        }
        if (!normalized.contains(candidate.toLowerCase(Locale.ROOT))) return candidate;
        for (long ordinal = 2L; ordinal > 1L; ordinal++) {
            String suffix = " (" + ordinal + ")";
            String base = candidate;
            int maxBaseLength = 48 - suffix.length();
            if (base.length() > maxBaseLength) base = base.substring(0, maxBaseLength);
            String unique = base + suffix;
            if (!normalized.contains(unique.toLowerCase(Locale.ROOT))) return unique;
        }
        return candidate + " (unique)";
    }

    private Settlement find(int dimension, int x, int z) {
        for (Settlement settlement : settlements)
            if (settlement.dimension == dimension && settlement.x == x && settlement.z == z)
                return settlement;
        return null;
    }

    static String createName(Random random, String region) {
        String key = region == null ? "" : region.toLowerCase(Locale.ROOT);
        String[] first;
        if (key.contains("vanilla_village")) {
            first = new String[] { "Oak", "Mill", "River", "Stone", "Green", "West", "East", "North",
                "South", "Brook", "Hill", "Meadow", "Red", "White", "Gold", "Willow" };
        } else if (key.contains("frost")) {
            first = new String[] { "Frost", "Snow", "Pale", "Winter", "Ice", "Cold", "Silver", "White",
                "Hail", "Glacier", "North", "Still", "Blue", "Shiver", "Rime", "Moon" };
        } else if (key.contains("marsh")) {
            first = new String[] { "Mire", "Reed", "Fen", "Bog", "Sedge", "Black", "Drowned", "Willow",
                "Silt", "Murk", "Crooked", "Low", "Moss", "Gloom", "Still", "Rush" };
        } else if (key.contains("ash")) {
            first = new String[] { "Ash", "Cinder", "Ember", "Char", "Soot", "Grey", "Coal", "Scorch",
                "Pyre", "Smoulder", "Black", "Fallow", "Dusk", "Wane", "Grim", "Hollow" };
        } else if (key.contains("forest") || key.contains("thicket")) {
            first = new String[] { "Thorn", "Briar", "Raven", "Hollow", "Elder", "Root", "Mourn", "Black",
                "Wyrd", "Gloam", "Crow", "Moss", "Grim", "Fallow", "Still", "Deep" };
        } else {
            first = new String[] { "Ash", "Dusk", "Raven", "Hollow", "Thorn", "Grey", "Mourn", "Elder",
                "Black", "Fallow", "Wyrd", "Cinder", "Gloam", "Briar", "Still", "Grim" };
        }
        String[] endings = { "ford", "watch", "hollow", "rest", "mere", "wick", "stead",
            "fall", "haven", "ridge", "fen", "grave", "wood", "cross", "hearth", "reach" };
        String name = first[random.nextInt(first.length)] + endings[random.nextInt(endings.length)];
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static final class Settlement {
        final int dimension, x, z;
        final String name, region;
        boolean discovered;
        Settlement(int dimension, int x, int z, String name, String region, boolean discovered) {
            this.dimension = dimension; this.x = x; this.z = z;
            this.name = name; this.region = region == null ? "unknown" : region;
            this.discovered = discovered;
        }
    }

    @Override public synchronized void readFromNBT(NBTTagCompound root) {
        settlements.clear();
        boolean namesNormalized = false;
        int version = root.getInteger("DataVersion");
        if (version < 0 || version > DATA_VERSION) return;
        NBTTagList list = root.getTagList("Settlements", 10);
        for (int i = 0; i < list.tagCount() && settlements.size() < MAX_SETTLEMENTS; i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            if (!tag.hasKey("Dimension", 3) || !tag.hasKey("X", 3) || !tag.hasKey("Z", 3)
                || !tag.hasKey("Name", 8)) continue;
            String name = tag.getString("Name");
            if (name.isEmpty() || name.length() > 48) continue;
            int dimension = tag.getInteger("Dimension");
            List<String> usedNames = new ArrayList<String>();
            for (Settlement existing : settlements)
                if (existing.dimension == dimension) usedNames.add(existing.name);
            String uniqueName = createUniqueName(name, usedNames);
            if (!uniqueName.equals(name)) namesNormalized = true;
            name = uniqueName;
            settlements.add(new Settlement(dimension, tag.getInteger("X"),
                tag.getInteger("Z"), name, tag.getString("Region"), tag.getBoolean("Discovered")));
        }
        if (namesNormalized) markDirty();
    }

    @Override public synchronized NBTTagCompound writeToNBT(NBTTagCompound root) {
        root.setInteger("DataVersion", DATA_VERSION);
        NBTTagList list = new NBTTagList();
        for (Settlement settlement : settlements) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("Dimension", settlement.dimension);
            tag.setInteger("X", settlement.x);
            tag.setInteger("Z", settlement.z);
            tag.setString("Name", settlement.name);
            tag.setString("Region", settlement.region);
            tag.setBoolean("Discovered", settlement.discovered);
            list.appendTag(tag);
        }
        root.setTag("Settlements", list);
        return root;
    }
}
