package com.franwdev.epicartifice.forge;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.config.EpicArtificeConfig;
import io.redspace.irons_artifice.api.GunAboutToShootEvent;
import io.redspace.irons_artifice.api.GunShootEvent;
import io.redspace.irons_artifice.data.ShotComponents;
import io.redspace.irons_artifice.gun.ShotProfile;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

/**
 * Synchronizes combat mechanics between Epic Fight and Iron's Arms 'n Artifice,
 * managing stamina checks and consumption during weapon use.
 */
@EventBusSubscriber(modid = EpicArtifice.MOD_ID)
public class CombatEventHandler {

    @SubscribeEvent
    public static void onGunAboutToShoot(GunAboutToShootEvent event) {
        if (!EpicArtificeConfig.ENABLE_STAMINA_REDUCTION.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        float requiredStamina = getRequiredStamina(event.getShotProfile());
        if (requiredStamina <= 0.0F) {
            return;
        }

        EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerPatch -> {
            if (!playerPatch.hasStamina(requiredStamina)) {
                event.setCanceled(true);
            }
        });
    }

    @SubscribeEvent
    public static void onGunShootPre(GunShootEvent.Pre event) {
        if (!EpicArtificeConfig.ENABLE_STAMINA_REDUCTION.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        float requiredStamina = getRequiredStamina(event.getShotProfile());
        if (requiredStamina <= 0.0F) {
            return;
        }

        EpicFightCapabilities.getUnparameterizedEntityPatch(player, ServerPlayerPatch.class).ifPresent(serverPlayerPatch -> {
            serverPlayerPatch.setStamina(Math.max(0.0F, serverPlayerPatch.getStamina() - requiredStamina));
            serverPlayerPatch.setStaminaRegenAwaitTicks(EpicArtificeConfig.STAMINA_REGEN_DELAY.get());
        });
    }

    private static final float BASE_PLAYER_STAMINA = 15.0F;

    private static float getRequiredStamina(ShotProfile profile) {
        String registryName = BuiltInRegistries.ITEM.getKey(profile.itemStack().getItem()).toString();
        List<? extends String> overrides = EpicArtificeConfig.WEAPON_STAMINA_OVERRIDES.get();

        for (String override : overrides) {
            String[] parts = override.split("=");
            if (parts.length == 2 && parts[0].trim().equals(registryName)) {
                try {
                    return Float.parseFloat(parts[1].trim());
                } catch (NumberFormatException e) {
                    return 0.0F;
                }
            }
        }

        float baseRecoil = profile.peek(ShotComponents.CAMERA_RECOIL).magnitude();
        float recoilMultiplier = (float) profile.value(ShotComponents.CAMERA_RECOIL_MULTIPLIER);
        return (baseRecoil / 100.0F) * BASE_PLAYER_STAMINA * recoilMultiplier * EpicArtificeConfig.STAMINA_MULTIPLIER.get().floatValue();
    }
}
