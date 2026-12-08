package com.franwdev.epicartifice.mixins.iaa;

import com.google.common.collect.Lists;
import io.redspace.irons_artifice.item.GunItem;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

@Mixin(value = CapabilityItem.class, remap = false)
public abstract class CapabilityItemMixin {

    @Inject(method = "getAutoAttackMotion", at = @At("HEAD"), cancellable = true)
    private void epicartifice$noPunchWithGuns(PlayerPatch<?> playerpatch, CallbackInfoReturnable<List<AnimationAccessor<? extends AttackAnimation>>> cir) {
        ItemStack stack = playerpatch.getOriginal().getMainHandItem();

        if (stack.getItem() instanceof GunItem) {
            cir.setReturnValue(Lists.newArrayList());
        }
    }
}
