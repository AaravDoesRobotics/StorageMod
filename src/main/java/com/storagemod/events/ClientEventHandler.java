package com.storagemod.events;

import com.storagemod.StorageMod;
import com.storagemod.client.KeyBindings;
import com.storagemod.client.gui.StorageGui;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientEventHandler {

    /**
     * Called every client tick; checks if our keybind was pressed.
     */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        // Only open on Hypixel
        if (!isOnHypixel(mc)) return;

        while (KeyBindings.OPEN_STORAGE.consumeClick()) {
            openStorageScreen(mc);
        }
    }

    /**
     * Intercept chat for /ec, /enderchest, /backpack commands typed by the player.
     * Since these are commands the player sends to the server, we open the local
     * GUI and ALSO let the packet through so Hypixel can process it.
     */
    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        // We detect when Hypixel opens the storage container by looking for the
        // window title sent in the packet — handled in the GUI class via container listener.
        // This event is just for feedback; the real intercept is the keybind.
    }

    // ------------------------------------------------------------------ helpers

    private static boolean isOnHypixel(Minecraft mc) {
        if (mc.getCurrentServer() == null) return false;
        String addr = mc.getCurrentServer().ip.toLowerCase();
        return addr.contains("hypixel.net");
    }

    public static void openStorageScreen(Minecraft mc) {
        StorageGui gui = new StorageGui(mc);
        mc.setScreen(gui);
        // Also send the real /storage command so Hypixel populates the container
        mc.player.connection.sendCommand("storage");
    }
}
