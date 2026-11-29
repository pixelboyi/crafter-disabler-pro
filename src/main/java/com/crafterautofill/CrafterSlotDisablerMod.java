package com.crafterautofill;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.screen.ingame.CrafterScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.CrafterScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CrafterSlotDisablerMod implements ClientModInitializer {

    public static KeyBinding fillKey;
    public static KeyBinding clearKey;

    @Override
    public void onInitializeClient() {
        fillKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crafterslotdisabler.fill",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_U,
                "Crafter Slot Disabler"
        ));

        clearKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crafterslotdisabler.clear",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "Crafter Slot Disabler"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!(client.currentScreen instanceof CrafterScreen)) return;

            CrafterScreenHandler handler = (CrafterScreenHandler) client.player.currentScreenHandler;

            while (fillKey.wasPressed()) {
                for (int slot = 0; slot < 9; slot++) {
                    if (!handler.isSlotDisabled(slot)) {
                        client.interactionManager.clickSlot(
                                handler.syncId, slot, 1,
                                SlotActionType.PICKUP, client.player
                        );
                    }
                }
                client.player.sendMessage(Text.literal("§aCrafter slots disabled!"), true);
            }

            while (clearKey.wasPressed()) {
                for (int slot = 0; slot < 9; slot++) {
                    if (handler.isSlotDisabled(slot)) {
                        client.interactionManager.clickSlot(
                                handler.syncId, slot, 1,
                                SlotActionType.PICKUP, client.player
                        );
                    }
                }
                client.player.sendMessage(Text.literal("§aCrafter slots enabled!"), true);
            }
        });
    }
}
