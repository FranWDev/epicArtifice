package com.franwdev.epicartifice.forge.client;

import com.franwdev.epicartifice.compat.shouldersurfing.ShoulderSurfingAimRotationHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ClientEventHandler {
    public static void registerClient() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(EpicArtificeKeyMappings::registerKeyMappings);
        MinecraftForge.EVENT_BUS.register(ClientEventHandler.class);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            EpicArtificeKeyMappings.onClientTick();
            ShoulderSurfingAimRotationHandler.onClientTick();
        }
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ShoulderSurfingAimRotationHandler.onRenderTick();
        }
    }
}
