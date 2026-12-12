package com.franwdev.epicartifice.network;

import com.franwdev.epicartifice.forge.gameasset.animation.type.GunMeleeAnimation;
import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.Animations;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.ironslib.kinetic_weapon.KineticWeapon;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

public class GunMeleeAttackPayload {

    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(EpicArtifice.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static final long STANDARD_COOLDOWN_MS = 700L;
    private static final long BAYONET_COOLDOWN_MS = 500L;
    private static final Map<UUID, Long> LAST_MELEE_TIME = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> COMBO_TOGGLE = new ConcurrentHashMap<>();

    public static void register() {
        CHANNEL.messageBuilder(GunMeleeAttackPayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(GunMeleeAttackPayload::encode)
                .decoder(GunMeleeAttackPayload::decode)
                .consumerMainThread(GunMeleeAttackPayload::handleServer)
                .add();
    }

    public static void sendToServer() {
        CHANNEL.sendToServer(new GunMeleeAttackPayload());
    }

    public static void encode(GunMeleeAttackPayload msg, FriendlyByteBuf buf) {
    }

    public static GunMeleeAttackPayload decode(FriendlyByteBuf buf) {
        return new GunMeleeAttackPayload();
    }

    public static void handleServer(GunMeleeAttackPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) {
                return;
            }

            ServerPlayerPatch patch = EpicFightCapabilities.getEntityPatch(player, ServerPlayerPatch.class);
            if (patch == null || !patch.isEpicFightMode()) {
                return;
            }

            ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!(heldItem.getItem() instanceof GunItem)) {
                return;
            }

            if (patch.getEntityState().inaction()) {
                return;
            }

            boolean hasBayonet = KineticWeapon.has(heldItem);
            long cooldownMs = hasBayonet ? BAYONET_COOLDOWN_MS : STANDARD_COOLDOWN_MS;
            long now = System.currentTimeMillis();
            Long lastTime = LAST_MELEE_TIME.get(player.getUUID());
            if (lastTime != null && (now - lastTime) < cooldownMs) {
                return;
            }
            LAST_MELEE_TIME.put(player.getUUID(), now);

            if (player.isUsingItem()) {
                player.stopUsingItem();
            }

            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );

            AnimationAccessor<GunMeleeAnimation> anim;
            if (hasBayonet) {
                anim = Animations.BIPED_BAYONET_THRUST;
            } else {
                boolean next = !COMBO_TOGGLE.getOrDefault(player.getUUID(), false);
                COMBO_TOGGLE.put(player.getUUID(), next);
                anim = next ? Animations.BIPED_GUN_MELEE1 : Animations.BIPED_GUN_MELEE2;
            }

            patch.playAnimationSynchronized(anim, 0.15F);
        });
        context.setPacketHandled(true);
    }

    public static void clearPlayerState(UUID playerId) {
        LAST_MELEE_TIME.remove(playerId);
        COMBO_TOGGLE.remove(playerId);
    }
}
