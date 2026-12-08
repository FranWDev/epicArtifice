package com.franwdev.epicartifice.forge;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.network.GunMeleeAttackPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import yesman.epicfight.api.animation.LivingMotion;

@EventBusSubscriber(modid = EpicArtifice.MOD_ID)
public class PlayerHandler {
    private static final Map<UUID, LivingMotion> preLivingMotions = new HashMap<>();

    @SubscribeEvent
    public static void onLogout(PlayerLoggedOutEvent event) {
        preLivingMotions.remove(event.getEntity().getUUID());
        GunMeleeAttackPayload.clearPlayerState(event.getEntity().getUUID());
    }

    public static Map<UUID, LivingMotion> getPreLivingMotions() {
        return preLivingMotions;
    }
}
