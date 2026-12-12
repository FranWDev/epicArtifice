package com.franwdev.epicartifice;

import com.franwdev.epicartifice.config.EpicArtificeConfig;
import com.franwdev.epicartifice.forge.PlayerHandler;
import com.franwdev.epicartifice.forge.ServerEventHandler;
import com.franwdev.epicartifice.forge.client.ClientEventHandler;
import com.franwdev.epicartifice.forge.world.capabilities.items.GunCapabilityPresets;
import com.franwdev.epicartifice.network.GunMeleeAttackPayload;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;

@Mod(EpicArtifice.MOD_ID)
public class EpicArtifice {
    public static final String MOD_ID = "epicartifice";

    public EpicArtifice() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EpicArtificeConfig.SPEC);

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::onCommonSetup);

        WeaponCategories.values();
        modEventBus.register(GunCapabilityPresets.class);
        GunMeleeAttackPayload.register();

        this.registerSharedEventListeners();

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientEventHandler::registerClient);
        DistExecutor.safeRunWhenOn(Dist.DEDICATED_SERVER, () -> ServerEventHandler::registerServer);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
    }

    private void registerSharedEventListeners() {
        MinecraftForge.EVENT_BUS.register(PlayerHandler.class);
    }
}
