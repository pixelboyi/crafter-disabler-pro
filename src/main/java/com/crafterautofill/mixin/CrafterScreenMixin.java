package com.crafterautofill.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CrafterScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.CrafterScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrafterScreen.class)
public abstract class CrafterScreenMixin extends HandledScreen<CrafterScreenHandler> {

    public CrafterScreenMixin(CrafterScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    /**
     * After the screen initialises, add two buttons:
     *   [Fill]  — disables all 9 crafter slots (makes them all dark/X)
     *   [Clear] — re-enables all 9 crafter slots (removes the X)
     */
    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        // The Crafter GUI texture is 176 × 166 px, centred on screen.
        int guiX = (client.getWindow().getScaledWidth()  - 176) / 2;
        int guiY = (client.getWindow().getScaledHeight() - 166) / 2;

        // "Fill" button — disables all 9 slots
        this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Fill"), btn -> disableAllSlots())
                .dimensions(guiX + 7, guiY - 22, 40, 18)
                .build()
        );

        // "Clear" button — re-enables all 9 slots
        this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Clear"), btn -> enableAllSlots())
                .dimensions(guiX + 51, guiY - 22, 40, 18)
                .build()
        );
    }

    // -------------------------------------------------------------------------
    // Slot toggling
    // -------------------------------------------------------------------------

    /**
     * Disables all 9 crafter input slots.
     *
     * In vanilla Minecraft, right-clicking an empty Crafter slot toggles it
     * between ENABLED (normal) and DISABLED (dark, shows X, blocks crafting there).
     * The client sends this via a normal PICKUP click on the slot index with button=1.
     * The server's CrafterScreenHandler.onSlotClick() intercepts empty right-clicks
     * and calls setSlotDisabled/setSlotEnabled on the block entity.
     *
     * We just need to right-click every slot that is currently ENABLED (not disabled).
     * CrafterScreenHandler exposes isSlotDisabled(int slot) for this check.
     */
    private void disableAllSlots() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.interactionManager == null || client.player == null) return;

        CrafterScreenHandler handler = this.handler;

        for (int slot = 0; slot < 9; slot++) {
            // Only click slots that are currently enabled (not already disabled).
            if (!handler.isSlotDisabled(slot)) {
                // Right-click (button=1) on an empty slot = toggle disabled state.
                client.interactionManager.clickSlot(
                    handler.syncId,
                    slot,
                    1,                      // right-click
                    SlotActionType.PICKUP,
                    client.player
                );
            }
        }
    }

    /**
     * Re-enables all 9 crafter input slots (removes the X / dark overlay).
     * Same mechanism — right-click a disabled slot to toggle it back on.
     */
    private void enableAllSlots() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.interactionManager == null || client.player == null) return;

        CrafterScreenHandler handler = this.handler;

        for (int slot = 0; slot < 9; slot++) {
            // Only click slots that are currently disabled.
            if (handler.isSlotDisabled(slot)) {
                client.interactionManager.clickSlot(
                    handler.syncId,
                    slot,
                    1,                      // right-click
                    SlotActionType.PICKUP,
                    client.player
                );
            }
        }
    }
}
