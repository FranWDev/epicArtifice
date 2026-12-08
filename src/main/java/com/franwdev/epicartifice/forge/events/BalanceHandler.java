package com.franwdev.epicartifice.forge.events;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.config.EpicArtificeConfig;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

/**
 * Client-side balance layer between Epic Fight and Iron's Arms 'n Artifice.
 * Centralizes movement-based restriction logic for aiming and reloading.
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = EpicArtifice.MOD_ID, value = Dist.CLIENT)
public class BalanceHandler {

    private static int inActionTicks = 0;
    private static int restrictionCooldown = 0;
    private static boolean currentTickRestricted = false;

    public static boolean isCurrentlyRestricted() {
        return currentTickRestricted;
    }

    public static boolean shouldBlockAiming(LocalPlayer player) {
        if (player == null) {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();

        boolean inAction = playerPatch != null
                && playerPatch.isEpicFightMode()
                && playerPatch.getEntityState().inaction()
                && EpicArtificeConfig.CANCEL_AIM_ON_ACTION.get();

        boolean sprintBlocked = (player.isSprinting() || mc.options.keySprint.isDown())
                && EpicArtificeConfig.FORCE_CANCEL_AIM_WHILE_SPRINTING.get();

        ItemStack held = player.getMainHandItem();
        boolean isReloading = held.getItem() instanceof GunItem && GunItem.isReloading(held);
        boolean isAirborne = !isReloading
                && !player.isPassenger()
                && ((!player.onGround() && Math.abs(player.getDeltaMovement().y) > 0.01)
                || mc.options.keyJump.isDown());

        return sprintBlocked || inAction || isAirborne;
    }

    public static boolean shouldBlockReloading(LocalPlayer player) {
        if (player == null) {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();

        if (player.isSprinting() && EpicArtificeConfig.CANCEL_RELOAD_ON_ACTION.get()) {
            return true;
        }

        boolean inAction = playerPatch != null
                && playerPatch.isEpicFightMode()
                && playerPatch.getEntityState().inaction()
                && EpicArtificeConfig.CANCEL_RELOAD_ON_ACTION.get();

        if (inAction && (player.onGround() || player.isPassenger())) {
            inActionTicks++;
        } else {
            inActionTicks = 0;
        }

        if ((!player.onGround() && !player.isPassenger()) || (mc.options.keyJump.isDown() && !player.isPassenger())) {
            return false;
        }

        return inActionTicks >= 2;
    }

    public static boolean shouldBeRestricted(LocalPlayer player) {
        if (player == null) {
            return false;
        }
        return shouldBlockAiming(player) || shouldBlockReloading(player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        boolean restricted = shouldBeRestricted(player);
        if (restricted) {
            restrictionCooldown = 1;
        } else if (restrictionCooldown > 0) {
            restrictionCooldown--;
            restricted = true;
        }

        currentTickRestricted = restricted;
    }

    private static boolean isAimingOrCharging(LocalPlayer player) {
        return GunItem.isScoping(player) || GunItem.isChargingBayonet(player);
    }

    public static void stopGunUse(Minecraft mc, LocalPlayer player) {
        player.stopUsingItem();
        if (mc.gameMode != null) {
            mc.gameMode.releaseUsingItem(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getItemInHand(event.getHand());
        if (!(stack.getItem() instanceof GunItem)) {
            return;
        }
        if (shouldBlockAiming(player) || isCurrentlyRestricted()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getEntity() != player) {
            return;
        }
        if (!(event.getItem().getItem() instanceof GunItem)) {
            return;
        }
        if (shouldBlockAiming(player) || isCurrentlyRestricted()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        if (isAimingOrCharging(player) && (shouldBlockAiming(player) || restrictionCooldown > 0)) {
            stopGunUse(mc, player);
        }
    }
}
