package com.franwdev.epicartifice.mixins.iaa;

import com.mojang.math.Axis;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

@Mixin(value = RenderEngine.class, remap = false)
public abstract class RenderEngineMixin {

    @Unique
    private static final long DRAW_TRANSITION_MS = 280L;

    @Unique
    private static boolean epicartifice$wasInaction = false;

    @Unique
    private static long epicartifice$drawStartMs = 0L;

    @Inject(method = "epicfight$renderHand(Lnet/neoforged/neoforge/client/event/RenderHandEvent;)V", at = @At("HEAD"), cancellable = true)
    private void epicartifice$skipFirstPersonOverride(RenderHandEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        ItemStack mainHand = mc.player.getMainHandItem();
        ItemStack offHand = mc.player.getOffhandItem();

        if (mainHand.getItem() instanceof GunItem || offHand.getItem() instanceof GunItem) {
            LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();

            if (playerPatch != null && playerPatch.isEpicFightMode()) {
                EntityState state = playerPatch.getEntityState();
                boolean isInaction = state.inaction();

                if (event.getHand() == InteractionHand.MAIN_HAND) {
                    if (epicartifice$wasInaction && !isInaction) {
                        epicartifice$drawStartMs = Util.getMillis();
                    }

                    epicartifice$wasInaction = isInaction;
                }

                if (isInaction) {
                    epicartifice$drawStartMs = 0L;
                    return;
                }

                if (epicartifice$drawStartMs > 0L) {
                    long elapsed = Util.getMillis() - epicartifice$drawStartMs;
                    if (elapsed < DRAW_TRANSITION_MS) {
                        boolean handHasGun = (event.getHand() == InteractionHand.MAIN_HAND && mainHand.getItem() instanceof GunItem)
                                || (event.getHand() == InteractionHand.OFF_HAND && offHand.getItem() instanceof GunItem);
                        if (handHasGun) {
                            float t = (float) elapsed / (float) DRAW_TRANSITION_MS;
                            float inv = 1.0F - t;
                            float eased = 1.0F - (inv * inv * inv);
                            float remaining = 1.0F - eased;
                            event.getPoseStack().translate(0.0F, -0.45F * remaining, 0.08F * remaining);
                            event.getPoseStack().mulPose(Axis.XP.rotationDegrees(-22.0F * remaining));
                        }
                    } else {
                        epicartifice$drawStartMs = 0L;
                    }
                }
            }

            ci.cancel();
        }
    }
}
