package com.darkworld.content;

import com.darkworld.world.biome.DarkBiomeDecorator;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Guards the standalone progression boundary for authored recipes and chest loot. */
public class DarkContentResourceTest {
    private static final String[] RECIPES = {
            "abyss_gate", "ancient_stone_bricks", "ashen_gate", "ashstone_bricks",
            "cleansing_tonic", "dark_alloy", "dark_alloy_boots", "dark_alloy_chestplate",
            "dark_alloy_helmet", "dark_alloy_leggings", "dark_forge", "darkforge_blade",
            "darkstone_bricks", "forgotten_gate", "froststone_bricks", "froststone_tiles",
            "heavy_cleaver", "oathbreaker", "peat_bricks", "ruin_brick_mossy",
            "rusted_sword", "scavenger_knife", "ward_charm", "rootbound_planks", "rootbound_fiber", "rootbound_shaft", "rootbound_pickaxe",
                "rootbound_axe", "rootbound_shovel", "ashen_pickaxe", "ashen_axe", "ashen_shovel", "dark_alloy_pickaxe", "dark_alloy_axe", "dark_alloy_shovel"
    };

    private static final String[] CHEST_LOOT = {
            "hamlet", "ruins", "crypt", "trial", "fortress", "watchtower", "shrine"
    };

    @Test
    public void authoredBiomeDecoratorDoesNotRunVanillaFeaturePasses() {
        // The DarkBlades world generators own vegetation, ores and structures.
        new DarkBiomeDecorator().decorate(null, null, null, null);
    }

    @Test
    public void authoredRecipesAreValidAndDoNotRequireVanillaItems() throws Exception {
        for (String recipe : RECIPES) {
            JsonObject root = readJson("assets/dark/recipes/" + recipe + ".json");
            assertTrue("Recipe must declare a crafting type: " + recipe, root.has("type"));
            List<String> ingredients = new ArrayList<String>();
            collectStrings(root, "item", ingredients);
            assertTrue("Recipe must have ingredients: " + recipe, !ingredients.isEmpty());
            for (String item : ingredients) {
                assertTrue("Vanilla ingredient in " + recipe + ": " + item, item.startsWith("dark:"));
            }
        }
    }

    @Test
    public void authoredItemModelsUseBundledDarkBladesTextures() throws Exception {
        String[] items = {
                "scavenger_meat", "field_ration", "ashen_core", "frost_crystal",
                "gloom_shard", "dark_alloy", "ancient_seal", "ward_charm",
                "cleansing_tonic", "ashen_ore_chunk", "scavenger_knife",
                "rusted_sword", "heavy_cleaver", "darkforge_blade", "oathbreaker",
                "rootbound_fiber", "rootbound_shaft", "rootbound_pickaxe", "rootbound_axe", "rootbound_shovel", "ashen_pickaxe", "ashen_axe", "ashen_shovel",
                "dark_alloy_helmet", "dark_alloy_chestplate", "dark_alloy_leggings", "dark_alloy_boots",
                "dark_alloy_pickaxe", "dark_alloy_axe", "dark_alloy_shovel"
        };
        for (String item : items) {
            JsonObject model = readJson("assets/dark/models/item/" + item + ".json");
            String texture = model.getAsJsonObject("textures").get("layer0").getAsString();
            assertEquals("Item model must use its own texture: " + item, "dark:items/" + item, texture);
            InputStream png = DarkContentResourceTest.class.getClassLoader()
                    .getResourceAsStream("assets/dark/textures/items/" + item + ".png");
            assertNotNull("Missing original item texture: " + item, png);
            png.close();
        }
    }

    @Test
    public void allAuthoredBlockModelsUseBundledDarkBladesTextures() throws Exception {
        String[] blocks = {
                "abyss_gate", "ancient_stone", "ancient_stone_bricks", "ashen_gate",
                "ashen_ore", "ashstone", "ashstone_bricks", "corrupted_stone",
                "cracked_ancient_stone", "cracked_ashstone_bricks", "cracked_darkstone_bricks",
                "dark_forge", "darkstone", "darkstone_bricks", "dead_soil", "forgotten_gate",
                "frost_crystal_ore", "froststone", "froststone_bricks", "froststone_tiles",
                "gloom_ore", "marsh_mud", "marshstone", "peat_bricks", "rootbound_leaves",
                "rootbound_log", "rootbound_planks", "rootbound_soil", "rootbound_sprout",
                "ruin_brick", "ruin_brick_cracked", "ruin_brick_mossy"
        };
        for (String block : blocks) {
            JsonObject model = readJson("assets/dark/models/block/" + block + ".json");
            JsonObject textures = model.getAsJsonObject("textures");
            String textureKey = "rootbound_sprout".equals(block) ? "cross" : "all";
            String texture = textures.get(textureKey).getAsString();
            assertTrue("Block model must use a DarkBlades texture: " + block,
                    texture.startsWith("dark:blocks/"));
            String textureName = texture.substring("dark:blocks/".length());
            InputStream png = DarkContentResourceTest.class.getClassLoader()
                    .getResourceAsStream("assets/dark/textures/blocks/" + textureName + ".png");
            assertNotNull("Missing referenced block texture: " + block + " -> " + texture, png);
            png.close();
        }
    }

    @Test
    public void darkAlloyArmorHasBundledLayerTextures() throws Exception {
        for (String layer : new String[] {"dark_alloy_layer_1", "dark_alloy_layer_2"}) {
            InputStream png = DarkContentResourceTest.class.getClassLoader()
                    .getResourceAsStream("assets/dark/textures/models/armor/" + layer + ".png");
            assertNotNull("Missing Dark Alloy armor layer: " + layer, png);
            png.close();
        }
    }

    @Test
    public void authoredChestLootIsValidAndDoesNotContainVanillaItems() throws Exception {
        for (String table : CHEST_LOOT) {
            JsonObject root = readJson("assets/dark/loot_tables/chests/" + table + ".json");
            assertTrue("Loot table must contain pools: " + table, root.has("pools"));
            List<String> names = new ArrayList<String>();
            collectStrings(root, "name", names);
            for (String item : names) {
                if (item.indexOf(':') >= 0) {
                    assertTrue("Vanilla loot item in " + table + ": " + item, item.startsWith("dark:"));
                }
            }
        }
    }

    private static JsonObject readJson(String path) throws Exception {
        InputStream stream = DarkContentResourceTest.class.getClassLoader().getResourceAsStream(path);
        assertNotNull("Missing resource: " + path, stream);
        try (InputStream input = stream;
             InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            JsonElement parsed = new JsonParser().parse(reader);
            assertTrue("Expected JSON object: " + path, parsed.isJsonObject());
            return parsed.getAsJsonObject();
        }
    }

    private static void collectStrings(JsonElement element, String targetKey, List<String> values) {
        if (element == null || element.isJsonNull()) return;
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collectStrings(child, targetKey, values);
            return;
        }
        if (!element.isJsonObject()) return;
        for (java.util.Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (targetKey.equals(entry.getKey()) && value.isJsonPrimitive()
                    && value.getAsJsonPrimitive().isString()) {
                values.add(value.getAsString());
            }
            collectStrings(value, targetKey, values);
        }
    }
}
