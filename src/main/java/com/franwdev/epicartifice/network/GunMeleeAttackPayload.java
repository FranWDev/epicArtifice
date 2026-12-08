package com.franwdev.epicartifice.network;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.Animations;
import com.franwdev.epicartifice.forge.gameasset.animation.type.GunMeleeAnimation;
import io.netty.buffer.ByteBuf;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.ironslib.kinetic_weapon.KineticWeapon;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

public record GunMeleeAttackPayload() implements CustomPacketPayload {

    public static final GunMeleeAttackPayload INSTANCE = new GunMeleeAttackPayload();
    public static final Type<GunMeleeAttackPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(EpicArtifice.MOD_ID, "gun_melee_attack")
    );
    public static final StreamCodec<ByteBuf, GunMeleeAttackPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private static final long STANDARD_COOLDOWN_MS = 700L;
    private static final long BAYONET_COOLDOWN_MS = 500L;
    private static final Map<UUID, Long> LAST_MELEE_TIME = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> COMBO_TOGGLE = new ConcurrentHashMap<>();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(GunMeleeAttackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!player.isAlive() || player.isSpectator()) {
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
    }

    public static void clearPlayerState(UUID playerId) {
        LAST_MELEE_TIME.remove(playerId);
        COMBO_TOGGLE.remove(playerId);
    }
}
