package com.franwdev.epicartifice;

import com.franwdev.epicartifice.config.EpicArtificeConfig;
import com.franwdev.epicartifice.forge.PlayerHandler;
import com.franwdev.epicartifice.forge.ServerEventHandler;
import com.franwdev.epicartifice.forge.client.ClientEventHandler;
import com.franwdev.epicartifice.forge.client.EpicArtificeKeyMappings;
import com.franwdev.epicartifice.forge.world.capabilities.items.GunCapabilityPresets;
import com.franwdev.epicartifice.forge.world.capabilities.items.GunCapabilityProvider;
import com.franwdev.epicartifice.network.GunMeleeAttackPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;

@Mod(EpicArtifice.MOD_ID)
public class EpicArtifice {
    public static final String MOD_ID = "epicartifice";

    public EpicArtifice(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, EpicArtificeConfig.SPEC);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(GunCapabilityProvider::registerCapabilities);
        modEventBus.addListener(this::registerPayloads);

        WeaponCategories.values();

        this.registerSharedEventListeners();
        GunCapabilityPresets.register();

        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(EpicArtificeKeyMappings::registerKeyMappings);
            ClientEventHandler.registerClient();
        } else {
            ServerEventHandler.registerServer();
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(MOD_ID).playToServer(
                GunMeleeAttackPayload.TYPE,
                GunMeleeAttackPayload.STREAM_CODEC,
                GunMeleeAttackPayload::handleServer
        );
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
    }

    private void registerSharedEventListeners() {
        NeoForge.EVENT_BUS.register(PlayerHandler.class);
    }
}
