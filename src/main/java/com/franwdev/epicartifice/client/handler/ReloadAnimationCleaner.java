package com.franwdev.epicartifice.client.handler;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.type.LockedAnimation;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.api.client.animation.ClientAnimator;
import yesman.epicfight.api.client.animation.Layer;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

/**
 * Detects when dodge/action ends (inaction() true -> false) and cleans up the reload layer if no longer reloading.
 */
@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = EpicArtifice.MOD_ID, value = Dist.CLIENT)
public class ReloadAnimationCleaner {

    private static boolean wasInaction = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null) {
            wasInaction = false;
            return;
        }

        LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();
        if (playerPatch == null || !playerPatch.isEpicFightMode()) {
            wasInaction = false;
            return;
        }

        EntityState state = playerPatch.getEntityState();
        boolean isInaction = state.inaction();

        if (wasInaction && !isInaction) {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof GunItem && !GunItem.isReloading(stack)) {
                ClientAnimator animator = (ClientAnimator) playerPatch.getAnimator();
                if (animator != null) {
                    Layer middleLayer = animator.getCompositeLayer(Layer.Priority.MIDDLE);
                    if (middleLayer != null && !middleLayer.isOff()) {
                        DynamicAnimation currentAnim = middleLayer.animationPlayer.getRealAnimation() != null
                                ? middleLayer.animationPlayer.getRealAnimation().get()
                                : null;
                        if (currentAnim instanceof LockedAnimation) {
                            middleLayer.off(playerPatch);
                        }
                    }
                }
            }
        }

        wasInaction = isInaction;
    }
}
