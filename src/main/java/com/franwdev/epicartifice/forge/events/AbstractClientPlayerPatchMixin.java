package com.franwdev.epicartifice.forge.events;

import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.entity.ModifyPlayerLivingMotionEvent;

@OnlyIn(Dist.CLIENT)
public class AbstractClientPlayerPatchMixin {

    public static void register() {
        EpicFightClientEventHooks.Entity.MODIFY_PLAYER_LIVING_MOTION_COMPOSITE.registerEvent(
                AbstractClientPlayerPatchMixin::onCompositeMotion,
                "epicartifice_motion_composite",
                -1000
        );
    }

    public static void onCompositeMotion(ModifyPlayerLivingMotionEvent.CompositeLayer event) {
        if (!(event.getPlayerPatch().getOriginal() instanceof AbstractClientPlayer player)) {
            return;
        }
        if (!event.getPlayerPatch().isEpicFightMode()) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof GunItem)) {
            return;
        }

        boolean restricted = player.isLocalPlayer() && BalanceHandler.shouldBeRestricted((LocalPlayer) player);
        boolean inAction = event.getPlayerPatch().getEntityState().inaction();

        if (GunItem.isScoping(player) && !restricted && !inAction) {
            event.setMotion(LivingMotions.AIM);
            return;
        }

        if (GunItem.isChargingBayonet(player) && !inAction) {
            event.setMotion(LivingMotions.AIM);
            return;
        }

        if (GunItem.isReloading(stack) && !restricted) {
            event.setMotion(LivingMotions.RELOAD);
        }
    }
}
