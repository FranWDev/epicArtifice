package com.franwdev.epicartifice.forge.combat;

import com.franwdev.epicartifice.config.EpicArtificeConfig;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class GunMobHelper {
    private static final double MELEE_RANGE_SQR = 2.5D * 2.5D;

    private GunMobHelper() {
    }

    public static boolean shouldSuppressMelee(Mob mob) {
        if (mob == null || !(mob.getMainHandItem().getItem() instanceof GunItem)) {
            return false;
        }
        if (!EpicArtificeConfig.ALLOW_GUNNER_CLOSE_MELEE.get()) {
            return true;
        }
        LivingEntity target = mob.getTarget();
        return target == null || mob.distanceToSqr(target) > MELEE_RANGE_SQR;
    }
}
