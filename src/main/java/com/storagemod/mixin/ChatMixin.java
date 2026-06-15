package com.storagemod.mixin;

import com.storagemod.events.ClientEventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts the server packet that opens a new container screen.
 * If we're on Hypixel and the title contains "Ender Chest" or "Backpack",
 * we redirect to our custom StorageGui instead of the vanilla chest screen.
 */
@Mixin(ClientPacketListener.class)
public class ChatMixin {

    @Inject(method = "handleOpenScreen", at = @At("HEAD"), cancellable = true)
    private void onOpenScreen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.getCurrentServer() == null) return;

        String addr = mc.getCurrentServer().ip.toLowerCase();
        if (!addr.contains("hypixel.net")) return;

        String title = packet.getTitle().getString();

        if (title.contains("Ender Chest") || title.contains("Backpack")) {
            // Cancel vanilla screen open; our StorageGui was already opened by the keybind.
            // We only cancel to avoid double-opening vanilla chest on top of our GUI.
            if (mc.screen instanceof com.storagemod.client.gui.StorageGui) {
                ci.cancel();
            }
        }
    }
}
