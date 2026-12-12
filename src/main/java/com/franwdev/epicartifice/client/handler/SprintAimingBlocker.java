package com.franwdev.epicartifice.client.handler;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.config.EpicArtificeConfig;
import com.franwdev.epicartifice.forge.events.BalanceHandler;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

/**
 * Prevents scoping with a gun while sprinting.
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.FORGE, value = Dist.CLIENT)
public class SprintAimingBlocker {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.isPaused()) {
            return;
        }

        if (!EpicArtificeConfig.FORCE_CANCEL_AIM_WHILE_SPRINTING.get()) {
            return;
        }

        if ((GunItem.isScoping(player) || GunItem.isChargingBayonet(player))
                && (player.isSprinting() || mc.options.keySprint.isDown())) {
            BalanceHandler.stopGunUse(mc, player);
        }
    }
}
