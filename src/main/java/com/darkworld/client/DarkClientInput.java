package com.darkworld.client;

import com.darkworld.network.NetworkHandler;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public final class DarkClientInput {
    private static final KeyBinding DODGE = new KeyBinding(
            "key.dark.dodge", Keyboard.KEY_V, "key.categories.movement");

    public static void register() {
        ClientRegistry.registerKeyBinding(DODGE);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DarkClientInput());
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        while (DODGE.isPressed()) NetworkHandler.sendDodgeRequest();
    }
}
