package com.franwdev.epicartifice.compat.shouldersurfing;

import com.franwdev.epicartifice.forge.events.BalanceHandler;
import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

public class ShoulderSurfingCompatHelper {
    public static final String SHOULDER_SURFING_MODID = "shouldersurfing";

    public static boolean isShoulderSurfingLoaded() {
        return ModList.get().isLoaded(SHOULDER_SURFING_MODID);
    }

    public static boolean isActiveShoulderSurfing() {
        if (!isShoulderSurfingLoaded()) {
            return false;
        }
        try {
            return IShoulderSurfing.getInstance().isShoulderSurfing();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isHoldingGun(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack mainHand = entity.getMainHandItem();
        return mainHand.getItem() instanceof GunItem;
    }

    public static boolean isAimingGun(LivingEntity entity) {
        if (!isHoldingGun(entity)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && BalanceHandler.isCurrentlyRestricted()) {
            return false;
        }
        return GunItem.isScoping(entity);
    }

    public static boolean isShootingGun(LivingEntity entity) {
        if (!isHoldingGun(entity)) {
            return false;
        }
        ItemStack mainHand = entity.getMainHandItem();
        if (FireDelayState.isActive(entity, mainHand)) {
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        return entity == mc.player
                && mc.screen == null
                && mc.options.keyAttack.isDown()
                && !GunItem.isReloading(mainHand);
    }
}
