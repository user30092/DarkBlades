package com.darkworld.world.settlement;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

public class SettlementMapDataTest {
    @Test public void persistedNamesAndDiscoveryFlagsSurviveRoundTrip() {
        SettlementMapData original = new SettlementMapData(SettlementMapData.DATA_NAME);
        NBTTagCompound saved = new NBTTagCompound();
        saved.setInteger("DataVersion", 1);
        NBTTagList entries = new NBTTagList();
        entries.appendTag(settlement(0, 120, -40, "Ashford", true));
        entries.appendTag(settlement(0, 900, 600, "Thornwatch", false));
        saved.setTag("Settlements", entries);

        original.readFromNBT(saved);
        NBTTagCompound encoded = original.writeToNBT(new NBTTagCompound());
        SettlementMapData restored = new SettlementMapData(SettlementMapData.DATA_NAME);
        restored.readFromNBT(encoded);

        NBTTagList restoredEntries = encoded.getTagList("Settlements", 10);
        assertEquals(2, restoredEntries.tagCount());
        assertEquals("Ashford", restoredEntries.getCompoundTagAt(0).getString("Name"));
        assertTrue(restoredEntries.getCompoundTagAt(0).getBoolean("Discovered"));
        assertFalse(restoredEntries.getCompoundTagAt(1).getBoolean("Discovered"));
        assertEquals(2, restored.getRegisteredCount());
        assertEquals(1, restored.getDiscoveredCount(0));
    }

    @Test public void clientSnapshotContainsOnlyDiscoveredSettlementsInRequestedDimension() {
        SettlementMapData data = new SettlementMapData(SettlementMapData.DATA_NAME);
        NBTTagCompound saved = new NBTTagCompound();
        saved.setInteger("DataVersion", 1);
        NBTTagList entries = new NBTTagList();
        entries.appendTag(settlement(0, 120, -40, "Ashford", true));
        entries.appendTag(settlement(0, 900, 600, "Thornwatch", false));
        entries.appendTag(settlement(71, 100, 100, "Gloamreach", true));
        saved.setTag("Settlements", entries);
        data.readFromNBT(saved);

        NBTTagCompound snapshot = data.createClientSnapshot(0, 0, 0);
        NBTTagList visible = snapshot.getTagList("Settlements", 10);
        assertEquals(1, visible.tagCount());
        assertEquals("Ashford", visible.getCompoundTagAt(0).getString("Name"));
        assertEquals(0, snapshot.getInteger("Dimension"));
    }

    @Test public void snapshotIsBoundedToNearest256Settlements() {
        SettlementMapData data = new SettlementMapData(SettlementMapData.DATA_NAME);
        NBTTagCompound saved = new NBTTagCompound();
        saved.setInteger("DataVersion", 1);
        NBTTagList entries = new NBTTagList();
        for (int i = 0; i < 300; i++)
            entries.appendTag(settlement(0, i * 4, 0, "Village" + i, true));
        saved.setTag("Settlements", entries);
        data.readFromNBT(saved);

        NBTTagList visible = data.createClientSnapshot(0, 0, 0).getTagList("Settlements", 10);
        assertEquals(256, visible.tagCount());
        assertEquals("Village0", visible.getCompoundTagAt(0).getString("Name"));
    }


    @Test public void settlementNamesAreStableAndRegionAware() {
        String vanillaA = SettlementMapData.createName(new Random(9137L), "vanilla_village");
        String vanillaB = SettlementMapData.createName(new Random(9137L), "vanilla_village");
        String ash = SettlementMapData.createName(new Random(9137L), "dark:ashen_wastes");
        assertEquals(vanillaA, vanillaB);
        assertNotEquals(vanillaA, ash);
        assertTrue(vanillaA.length() >= 5 && vanillaA.length() <= 32);
        assertTrue(ash.length() >= 5 && ash.length() <= 32);
    }

    private static NBTTagCompound settlement(int dimension, int x, int z,
                                             String name, boolean discovered) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Dimension", dimension);
        tag.setInteger("X", x);
        tag.setInteger("Z", z);
        tag.setString("Name", name);
        tag.setString("Region", "test");
        tag.setBoolean("Discovered", discovered);
        return tag;
    }
}
