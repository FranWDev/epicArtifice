package com.franwdev.epicartifice.mixins.iaa;

import com.franwdev.epicartifice.forge.combat.GunMobHelper;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.entity.ai.goal.TargetChasingGoal;

@Mixin(value = MeleeAttackGoal.class, remap = false)
public abstract class MeleeAttackGoalMixin {

    @Shadow
    @Final
    protected PathfinderMob mob;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, remap = false)
    private void epicartifice$noChasingWithGuns(CallbackInfoReturnable<Boolean> cir) {
        if (this.epicartifice$isSuppressed()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true, remap = false)
    private void epicartifice$stopChasingWithGuns(CallbackInfoReturnable<Boolean> cir) {
        if (this.epicartifice$isSuppressed()) {
            cir.setReturnValue(false);
        }
    }

    private boolean epicartifice$isSuppressed() {
        return (Object) this instanceof TargetChasingGoal && GunMobHelper.shouldSuppressMelee(this.mob);
    }
}
