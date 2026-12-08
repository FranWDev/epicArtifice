package com.franwdev.epicartifice.forge.client;

import com.franwdev.epicartifice.network.GunMeleeAttackPayload;
import com.mojang.blaze3d.platform.InputConstants;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

@OnlyIn(Dist.CLIENT)
public class EpicArtificeKeyMappings {

    public static final KeyMapping GUN_MELEE_KEY = new KeyMapping(
            "key.epicartifice.gun_melee",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.epicartifice"
    );

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(GUN_MELEE_KEY);
    }

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }

        while (GUN_MELEE_KEY.consumeClick()) {
            if (!(player.getMainHandItem().getItem() instanceof GunItem)) {
                continue;
            }
            LocalPlayerPatch patch = ClientEngine.getInstance().getPlayerPatch();
            if (patch == null || !patch.isEpicFightMode() || patch.getEntityState().inaction()) {
                continue;
            }
            PacketDistributor.sendToServer(GunMeleeAttackPayload.INSTANCE);
        }
    }
}
