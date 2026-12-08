package com.franwdev.epicartifice.mixins.iaa;

import com.franwdev.epicartifice.config.EpicArtificeConfig;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.client.camera.EpicFightCameraAPI;

@Mixin(value = EpicFightCameraAPI.class, remap = false)
public abstract class EpicFightCameraAPIMixin {

    @Shadow
    public abstract void setLockOn(boolean flag);

    @Shadow
    private boolean lockingOnTarget;

    @Inject(method = "setLockOn", at = @At("HEAD"), cancellable = true)
    private void epicartifice$preventLockOnWithGuns(boolean flag, CallbackInfo ci) {
        if (flag && EpicArtificeConfig.DISABLE_LOCK_ON.get()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && player.getMainHandItem().getItem() instanceof GunItem) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "preClientTick", at = @At("HEAD"))
    private void epicartifice$releaseLockOnOnUpdate(CallbackInfo ci) {
        if (this.lockingOnTarget && EpicArtificeConfig.DISABLE_LOCK_ON.get()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && player.getMainHandItem().getItem() instanceof GunItem) {
                this.setLockOn(false);
            }
        }
    }
}
