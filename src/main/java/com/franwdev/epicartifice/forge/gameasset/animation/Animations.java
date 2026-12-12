package com.franwdev.epicartifice.forge.gameasset.animation;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.type.GunAimAnimation;
import com.franwdev.epicartifice.forge.gameasset.animation.type.GunMeleeAnimation;
import com.franwdev.epicartifice.forge.gameasset.animation.type.GunMoveAnimation;
import com.franwdev.epicartifice.forge.gameasset.animation.type.LockedAnimation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.AnimationManager.AnimationBuilder;
import yesman.epicfight.api.animation.AnimationManager.AnimationRegistryEvent;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.model.armature.HumanoidArmature;

@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.MOD)
public class Animations {

    public static AnimationAccessor<GunAimAnimation> BIPED_HOLD_PISTOL;
    public static AnimationAccessor<GunMoveAnimation> BIPED_WALK_PISTOL;
    public static AnimationAccessor<GunMoveAnimation> BIPED_RUN_PISTOL;
    public static AnimationAccessor<GunMoveAnimation> BIPED_SNEAK_PISTOL;
    public static AnimationAccessor<GunAimAnimation> BIPED_PISTOL_AIM;
    public static AnimationAccessor<LockedAnimation> BIPED_PISTOL_RELOAD;
    public static AnimationAccessor<GunAimAnimation> BIPED_HOLD_RIFLE;
    public static AnimationAccessor<GunMoveAnimation> BIPED_WALK_RIFLE;
    public static AnimationAccessor<GunMoveAnimation> BIPED_RUN_RIFLE;
    public static AnimationAccessor<GunMoveAnimation> BIPED_SNEAK_RIFLE;
    public static AnimationAccessor<GunAimAnimation> BIPED_RIFLE_AIM;
    public static AnimationAccessor<LockedAnimation> BIPED_RIFLE_RELOAD;
    public static AnimationAccessor<GunMeleeAnimation> BIPED_GUN_MELEE1;
    public static AnimationAccessor<GunMeleeAnimation> BIPED_GUN_MELEE2;
    public static AnimationAccessor<GunMeleeAnimation> BIPED_BAYONET_THRUST;

    @SubscribeEvent
    public static void registerAnimations(AnimationRegistryEvent event) {
        event.newBuilder(EpicArtifice.MOD_ID, Animations::buildAnimations);
    }

    private static void buildAnimations(AnimationBuilder builder) {
        AssetAccessor<HumanoidArmature> bipedArmature = Armatures.BIPED;

        BIPED_HOLD_PISTOL = builder.nextAccessor("biped/living/hold_pistol", (accessor) -> new GunAimAnimation(
                0.15f, true, accessor, "biped/living/hold_pistol_mid", "biped/living/hold_pistol_up", "biped/living/hold_pistol_down", "biped/living/hold_pistol_up", bipedArmature
        ));
        BIPED_WALK_PISTOL = builder.nextAccessor("biped/living/walk_pistol", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/walk_pistol_mid", "biped/living/hold_pistol_up", "biped/living/hold_pistol_down", "biped/living/hold_pistol_up", bipedArmature
        ));
        BIPED_RUN_PISTOL = builder.nextAccessor("biped/living/run_pistol", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/run_pistol_mid", "biped/living/hold_pistol_up", "biped/living/hold_pistol_down", "biped/living/hold_pistol_up", bipedArmature
        ));
        BIPED_SNEAK_PISTOL = builder.nextAccessor("biped/living/sneak_pistol", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/sneak_pistol_mid", "biped/living/hold_pistol_up", "biped/living/hold_pistol_down", "biped/living/hold_pistol_up", bipedArmature
        ));
        BIPED_PISTOL_AIM = builder.nextAccessor("biped/combat/pistol_aim", (accessor) -> new GunAimAnimation(
                0.15f, true, accessor, "biped/combat/pistol_aim_mid", "biped/combat/pistol_aim_up", "biped/combat/pistol_aim_down", "biped/combat/pistol_aim_up", bipedArmature
        ));
        BIPED_PISTOL_RELOAD = builder.nextAccessor("biped/combat/pistol_reload", (accessor) -> new LockedAnimation(
                0.15f, true, accessor, "biped/combat/pistol_reload", bipedArmature
        ));

        BIPED_HOLD_RIFLE = builder.nextAccessor("biped/living/hold_rifle", (accessor) -> new GunAimAnimation(
                0.15f, true, accessor, "biped/living/hold_rifle_mid", "biped/living/hold_rifle_up", "biped/living/hold_rifle_down", "biped/living/hold_rifle_up", bipedArmature
        ));
        BIPED_WALK_RIFLE = builder.nextAccessor("biped/living/walk_rifle", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/walk_rifle_mid", "biped/living/hold_rifle_up", "biped/living/hold_rifle_down", "biped/living/hold_rifle_up", bipedArmature
        ));
        BIPED_RUN_RIFLE = builder.nextAccessor("biped/living/run_rifle", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/run_rifle_mid", "biped/living/hold_rifle_up", "biped/living/hold_rifle_down", "biped/living/hold_rifle_up", bipedArmature
        ));
        BIPED_SNEAK_RIFLE = builder.nextAccessor("biped/living/sneak_rifle", (accessor) -> new GunMoveAnimation(
                0.15f, true, accessor, "biped/living/sneak_rifle_mid", "biped/living/hold_rifle_up", "biped/living/hold_rifle_down", "biped/living/hold_rifle_up", bipedArmature
        ));
        BIPED_RIFLE_AIM = builder.nextAccessor("biped/combat/rifle_aim", (accessor) -> new GunAimAnimation(
                0.15f, true, accessor, "biped/combat/rifle_aim_mid", "biped/combat/rifle_aim_up", "biped/combat/rifle_aim_down", "biped/combat/rifle_aim_up", bipedArmature
        ));
        BIPED_RIFLE_RELOAD = builder.nextAccessor("biped/combat/rifle_reload", (accessor) -> new LockedAnimation(
                0.15f, true, accessor, "biped/combat/rifle_reload", bipedArmature
        ));

        BIPED_GUN_MELEE1 = builder.nextAccessor("biped/combat/gun_melee1", (accessor) -> new GunMeleeAnimation(
                0.15f, 0.05f, 0.15f, 0.7f, ColliderPreset.TOOLS, bipedArmature.get().toolR, accessor, "biped/combat/axe_auto1", bipedArmature
        ));
        BIPED_GUN_MELEE2 = builder.nextAccessor("biped/combat/gun_melee2", (accessor) -> new GunMeleeAnimation(
                0.15f, 0.05f, 0.15f, 0.85f, ColliderPreset.TOOLS, bipedArmature.get().toolR, accessor, "biped/combat/axe_auto2", bipedArmature
        ));
        BIPED_BAYONET_THRUST = builder.nextAccessor("biped/combat/bayonet_thrust", (accessor) -> new GunMeleeAnimation(
                0.10f, 0.25f, 0.50f, 0.85f, ColliderPreset.SPEAR, bipedArmature.get().toolR, accessor, "biped/combat/spear_dash", bipedArmature, true
        ));
    }
}
