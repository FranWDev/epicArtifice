package com.franwdev.epicartifice.mixins.iaa;

import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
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
    private static boolean epicartifice$wasInaction = false;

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

                if (epicartifice$wasInaction && !isInaction) {
                    ItemInHandRenderer itemRenderer = mc.getEntityRenderDispatcher().getItemInHandRenderer();
                    if (itemRenderer != null) {
                        ((ItemInHandRendererAccessor) itemRenderer).setMainHandHeight(0.0f);
                    }
                }

                epicartifice$wasInaction = isInaction;

                if (isInaction) {
                    return;
                }
            }

            ci.cancel();
        }
    }
}
