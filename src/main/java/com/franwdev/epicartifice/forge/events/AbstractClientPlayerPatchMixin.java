package com.franwdev.epicartifice.forge.events;

import com.franwdev.epicartifice.EpicArtifice;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.client.forgeevent.UpdatePlayerMotionEvent;

@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.FORGE, value = Dist.CLIENT)
public class AbstractClientPlayerPatchMixin {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCompositeMotion(UpdatePlayerMotionEvent.CompositeLayer event) {
        AbstractClientPlayer player = event.getPlayerPatch().getOriginal();
        if (player == null) {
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
