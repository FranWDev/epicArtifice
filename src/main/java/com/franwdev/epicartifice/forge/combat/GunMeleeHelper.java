package com.franwdev.epicartifice.forge.combat;

import io.redspace.irons_artifice.gun.ArmPoseKind;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.ironslib.kinetic_weapon.AttackRange;
import io.redspace.ironslib.kinetic_weapon.KineticWeapon;
import io.redspace.ironslib.registry.IronsLibRegistries;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.collider.Collider;
import yesman.epicfight.api.collider.MultiOBBCollider;

public class GunMeleeHelper {

    private static final float BASE_GUN_MELEE_REACH = 3.0F;
    private static final float BAYONET_REACH_BONUS = 1.2F;
    private static final float RIFLE_BUTT_DAMAGE = 2.0F;
    private static final float PISTOL_WHIP_DAMAGE = 1.0F;
    private static final float BAYONET_BASE_DAMAGE = 4.0F;
    private static final Map<Integer, Collider> COLLIDER_CACHE = new ConcurrentHashMap<>();

    public static float getEffectiveMeleeReach(LivingEntity entity, ItemStack heldItem) {
        if (heldItem.has(IronsLibRegistries.ComponentRegistry.ATTACK_RANGE.get())) {
            return AttackRange.of(entity, heldItem).maxReach();
        }
        float reach = BASE_GUN_MELEE_REACH;
        if (KineticWeapon.has(heldItem)) {
            reach += BAYONET_REACH_BONUS;
        }
        return reach;
    }

    public static Collider getDynamicCollider(LivingEntity entity, ItemStack heldItem) {
        boolean isRifle = heldItem.getItem() instanceof GunItem gunItem
                && gunItem.getGun().armPoseKind() == ArmPoseKind.RIFLE;
        boolean hasBayonet = KineticWeapon.has(heldItem);
        int key = (isRifle ? 2 : 0) + (hasBayonet ? 1 : 0);
        return COLLIDER_CACHE.computeIfAbsent(key, k -> createColliderForWeapon((k & 2) != 0, (k & 1) != 0));
    }

    private static Collider createColliderForWeapon(boolean isRifle, boolean hasBayonet) {
        double sizeXZ = isRifle ? 0.40D : 0.35D;
        double sizeY;
        double centerY;
        if (isRifle) {
            sizeY = hasBayonet ? 0.80D : 0.55D;
            centerY = hasBayonet ? -0.70D : -0.45D;
        } else {
            sizeY = hasBayonet ? 0.60D : 0.40D;
            centerY = hasBayonet ? -0.50D : -0.30D;
        }

        return new MultiOBBCollider(3, sizeXZ, sizeY, sizeXZ, 0.0D, centerY, 0.0D);
    }

    public static boolean applyMeleeHit(ServerPlayer player, LivingEntity target, ItemStack heldItem, GunItem gunItem) {
        if (target == null || !target.isAlive() || target == player) {
            return false;
        }

        float baseDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        DamageSource damageSource = player.serverLevel().damageSources().playerAttack(player);
        float enchantmentDamage = EnchantmentHelper.modifyDamage(player.serverLevel(), heldItem, target, damageSource, 0.0F);

        KineticWeapon kineticWeapon = KineticWeapon.get(heldItem);
        boolean hasBayonet = kineticWeapon != null;
        float weaponBonus;
        if (hasBayonet) {
            weaponBonus = BAYONET_BASE_DAMAGE * kineticWeapon.damageMultiplier();
        } else {
            weaponBonus = gunItem.getGun().armPoseKind() == ArmPoseKind.RIFLE ? RIFLE_BUTT_DAMAGE : PISTOL_WHIP_DAMAGE;
        }

        float attackDamage = baseDamage + weaponBonus + enchantmentDamage;

        if (target.hurt(damageSource, attackDamage)) {
            spawnSuccessfulHitParticles(player, target);

            SoundEvent hitSound = SoundEvents.PLAYER_ATTACK_WEAK;
            if (hasBayonet && kineticWeapon.hitSound().isPresent()) {
                hitSound = kineticWeapon.hitSound().get().value();
            }

            player.level().playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                hitSound,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
            );

            applyKnockback(player, target, heldItem, hasBayonet);
            applySpecialEnchantments(heldItem, target);
            return true;
        }

        return false;
    }

    public static void damageWeapon(ServerPlayer player, ItemStack heldItem) {
        if (heldItem != null && !heldItem.isEmpty() && heldItem.isDamageableItem()) {
            heldItem.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }

    private static void applySpecialEnchantments(ItemStack gunStack, LivingEntity target) {
        int fireAspectLevel = getEnchantmentLevel(gunStack, Enchantments.FIRE_ASPECT);
        if (fireAspectLevel > 0) {
            target.igniteForSeconds(fireAspectLevel * 4);
        }
    }

    private static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        int[] level = {0};
        EnchantmentHelper.runIterationOnItem(stack, (holder, enchantmentLevel) -> {
            if (holder.is(enchantment)) {
                level[0] = Math.max(level[0], enchantmentLevel);
            }
        });
        return level[0];
    }

    private static void applyKnockback(Player player, LivingEntity target, ItemStack stack, boolean hasBayonet) {
        int knockbackLevel = getEnchantmentLevel(stack, Enchantments.KNOCKBACK);
        float baseKnockback = hasBayonet ? 0.6F : 0.4F;
        Vec3 direction = target.position().subtract(player.position()).normalize();
        target.knockback(baseKnockback + (knockbackLevel * 0.5F), -direction.x(), -direction.z());
    }

    private static void spawnSuccessfulHitParticles(ServerPlayer player, LivingEntity target) {
        Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
        ClientboundLevelParticlesPacket sweepPacket = new ClientboundLevelParticlesPacket(
            ParticleTypes.SWEEP_ATTACK,
            true,
            targetPos.x,
            targetPos.y,
            targetPos.z,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            1
        );
        player.connection.send(sweepPacket);

        for (int i = 0; i < 5; i++) {
            double offsetX = (Math.random() - 0.5) * 0.5;
            double offsetY = (Math.random() - 0.5) * 0.5;
            double offsetZ = (Math.random() - 0.5) * 0.5;

            ClientboundLevelParticlesPacket critPacket = new ClientboundLevelParticlesPacket(
                ParticleTypes.CRIT,
                true,
                targetPos.x + offsetX,
                targetPos.y + offsetY,
                targetPos.z + offsetZ,
                0.0F,
                0.1F,
                0.0F,
                0.1F,
                1
            );
            player.connection.send(critPacket);
        }
    }
}
