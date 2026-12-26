package com.darkworld.client;

import com.darkworld.network.NetworkHandler;
import com.darkworld.core.PlayerAttribute;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public final class DarkClientInput {
    private static final KeyBinding DODGE = new KeyBinding("key.dark.dodge", Keyboard.KEY_V, "key.categories.movement");
    private static final KeyBinding JOURNAL = new KeyBinding("key.dark.journal", Keyboard.KEY_J, "key.categories.inventory");
    private static final KeyBinding ATTRIBUTES = new KeyBinding("key.dark.attributes", Keyboard.KEY_K, "key.categories.inventory");
    private static final KeyBinding SETTLEMENT_MAP = new KeyBinding("key.dark.settlement_map", Keyboard.KEY_M, "key.categories.inventory");
    public static void register() {
        ClientRegistry.registerKeyBinding(DODGE);
        ClientRegistry.registerKeyBinding(JOURNAL);
        ClientRegistry.registerKeyBinding(ATTRIBUTES);
        ClientRegistry.registerKeyBinding(SETTLEMENT_MAP);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DarkClientInput());
    }
    @SubscribeEvent public void onKeyInput(InputEvent.KeyInputEvent event) {
        while (DODGE.isPressed()) NetworkHandler.sendDodgeRequest();
        while (JOURNAL.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new DarkJournalScreen());
        while (ATTRIBUTES.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new DarkAttributeScreen());
        while (SETTLEMENT_MAP.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new DarkSettlementMapScreen());
    }
}
