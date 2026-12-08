package com.franwdev.epicartifice.client.handler;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.config.EpicArtificeConfig;
import com.franwdev.epicartifice.forge.events.BalanceHandler;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Prevents scoping with a gun while sprinting.
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = EpicArtifice.MOD_ID, value = Dist.CLIENT)
public class SprintAimingBlocker {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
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
