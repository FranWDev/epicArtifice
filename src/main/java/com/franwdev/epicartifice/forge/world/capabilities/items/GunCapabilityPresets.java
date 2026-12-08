package com.franwdev.epicartifice.forge.world.capabilities.items;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.Animations;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Builder;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Styles;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;
import yesman.epicfight.world.capabilities.item.CapabilityItem.ZoomInType;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

public class GunCapabilityPresets {
    public static final Function<Item, Builder<?>> PISTOL = item -> WeaponCapability.builder()
            .category(WeaponCategories.NOT_WEAPON)
            .styleProvider(entitypatch -> Styles.ONE_HAND)
            .collider(ColliderPreset.TOOLS)
            .canBePlacedOffhand(true)
            .zoomInType(ZoomInType.AIMING)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.IDLE, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.ANGRY, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.KNEEL, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.WALK, Animations.BIPED_WALK_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.CHASE, Animations.BIPED_WALK_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.SNEAK, Animations.BIPED_SNEAK_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.SWIM, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.FLOAT, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.FLY, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.MOUNT, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.SIT, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.CREATIVE_FLY, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.CREATIVE_IDLE, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.FALL, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.JUMP, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.RELOAD, Animations.BIPED_PISTOL_RELOAD)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.SHOT, Animations.BIPED_HOLD_PISTOL)
            .livingMotionModifier(Styles.ONE_HAND, LivingMotions.AIM, Animations.BIPED_PISTOL_AIM)
            .newStyleCombo(Styles.ONE_HAND, Animations.BIPED_GUN_MELEE1, Animations.BIPED_GUN_MELEE2);

    public static final Function<Item, Builder<?>> RIFLE = item -> WeaponCapability.builder()
            .category(WeaponCategories.NOT_WEAPON)
            .styleProvider(entitypatch -> Styles.TWO_HAND)
            .collider(ColliderPreset.SPEAR)
            .canBePlacedOffhand(false)
            .zoomInType(ZoomInType.AIMING)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.IDLE, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.ANGRY, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.KNEEL, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.CHASE, Animations.BIPED_WALK_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.SNEAK, Animations.BIPED_SNEAK_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.SWIM, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.FLOAT, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.FLY, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.MOUNT, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.SIT, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.CREATIVE_FLY, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.CREATIVE_IDLE, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.FALL, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.JUMP, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.RELOAD, Animations.BIPED_RIFLE_RELOAD)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.SHOT, Animations.BIPED_HOLD_RIFLE)
            .livingMotionModifier(Styles.TWO_HAND, LivingMotions.AIM, Animations.BIPED_RIFLE_AIM)
            .newStyleCombo(Styles.TWO_HAND, Animations.BIPED_GUN_MELEE1, Animations.BIPED_GUN_MELEE2, Animations.BIPED_BAYONET_THRUST);

    public static void register() {
        EpicFightEventHooks.Registry.WEAPON_CAPABILITY_PRESET.registerEvent(GunCapabilityPresets::onWeaponCapabilityPresetRegister);
    }

    public static void onWeaponCapabilityPresetRegister(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicArtifice.MOD_ID, "pistol"), PISTOL);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicArtifice.MOD_ID, "rifle"), RIFLE);
    }
}
