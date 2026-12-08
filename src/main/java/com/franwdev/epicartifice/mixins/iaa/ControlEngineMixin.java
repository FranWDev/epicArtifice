package com.franwdev.epicartifice.mixins.iaa;

import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.client.events.engine.ControlEngine;

/**
 * Mitigates input conflict by preventing Epic Fight combat actions while holding or scoping a gun.
 */
@Mixin(value = ControlEngine.class, remap = false)
public abstract class ControlEngineMixin {

    @Inject(method = "maybeAttack", at = @At("HEAD"), cancellable = true)
    private void epicartifice$maybeAttack(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof GunItem || GunItem.isScoping(player)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "handleSeparateWeaponInnateSkill", at = @At("HEAD"), cancellable = true)
    private void epicartifice$handleSeparateWeaponInnateSkill(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getMainHandItem().getItem() instanceof GunItem) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldDisableVanillaAttack", at = @At("HEAD"), cancellable = true)
    private static void epicartifice$shouldDisableVanillaAttack(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof GunItem || GunItem.isScoping(player)) {
                cir.setReturnValue(true);
            }
        }
    }
}
