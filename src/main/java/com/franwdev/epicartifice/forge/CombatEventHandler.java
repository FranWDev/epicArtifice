package com.franwdev.epicartifice.forge;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.config.EpicArtificeConfig;
import io.redspace.irons_artifice.api.GunAboutToShootEvent;
import io.redspace.irons_artifice.api.GunShootEvent;
import io.redspace.irons_artifice.data.ShotComponents;
import io.redspace.irons_artifice.gun.ShotProfile;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

/**
 * Synchronizes combat mechanics between Epic Fight and Iron's Arms 'n Artifice,
 * managing stamina checks and consumption during weapon use.
 */
@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.FORGE)
public class CombatEventHandler {

    private static final float BASE_PLAYER_STAMINA = 15.0F;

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

        PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (playerPatch != null && !playerPatch.hasStamina(requiredStamina)) {
            event.setCanceled(true);
        }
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

        ServerPlayerPatch serverPlayerPatch = EpicFightCapabilities.getEntityPatch(player, ServerPlayerPatch.class);
        if (serverPlayerPatch != null) {
            serverPlayerPatch.setStamina(Math.max(0.0F, serverPlayerPatch.getStamina() - requiredStamina));
            serverPlayerPatch.setStaminaRegenAwaitTicks(EpicArtificeConfig.STAMINA_REGEN_DELAY.get());
        }
    }

    private static float getRequiredStamina(ShotProfile profile) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(profile.itemStack().getItem());
        String registryName = itemId != null ? itemId.toString() : "";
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
