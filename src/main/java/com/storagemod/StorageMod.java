package com.storagemod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.storagemod.client.KeyBindings;
import com.storagemod.events.ClientEventHandler;

@Mod("storagemod")
public class StorageMod {

    public static final String MOD_ID = "storagemod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public StorageMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::clientSetup);
        MinecraftForge.EVENT_BUS.register(new ClientEventHandler());
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        KeyBindings.register();
        LOGGER.info("[StorageMod] Client setup complete.");
    }
}
