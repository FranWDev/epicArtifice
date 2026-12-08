package com.franwdev.epicartifice.mixins.iaa;

import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.client.input.DiscreteActionHandler;
import yesman.epicfight.client.input.DiscreteInputActionTrigger;

/**
 * Prevents Epic Fight from consuming mouse clicks when holding a gun so Iron's Arms 'n Artifice handles firing and scoping.
 */
@Mixin(value = DiscreteInputActionTrigger.class, remap = false)
public abstract class DiscreteInputActionTriggerMixin {

    @Inject(method = "handleKeyboardAndMouse", at = @At("HEAD"), cancellable = true)
    private static void epicartifice$handleKeyboardAndMouse(KeyMapping keyMapping, DiscreteActionHandler handler, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof GunItem) {
            if (keyMapping == mc.options.keyAttack || keyMapping == mc.options.keyUse) {
                ci.cancel();
                return;
            }
        }

        if (GunItem.isScoping(player) && keyMapping == mc.options.keyAttack) {
            ci.cancel();
        }
    }
}
