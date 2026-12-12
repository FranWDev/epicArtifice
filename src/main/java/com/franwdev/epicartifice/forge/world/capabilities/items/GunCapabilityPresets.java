package com.franwdev.epicartifice.forge.world.capabilities.items;

import com.franwdev.epicartifice.EpicArtifice;
import com.franwdev.epicartifice.forge.gameasset.animation.Animations;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Builder;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;
import yesman.epicfight.world.capabilities.item.CapabilityItem.ZoomInType;
import yesman.epicfight.world.capabilities.item.RangedWeaponCapability;

@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.MOD)
public class GunCapabilityPresets {
    public static final Function<Item, Builder> PISTOL = item -> ((RangedWeaponCapability.Builder) RangedWeaponCapability.builder())
            .addAnimationsModifier(LivingMotions.IDLE, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.ANGRY, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.KNEEL, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.WALK, Animations.BIPED_WALK_PISTOL)
            .addAnimationsModifier(LivingMotions.CHASE, Animations.BIPED_WALK_PISTOL)
            .addAnimationsModifier(LivingMotions.RUN, Animations.BIPED_RUN_PISTOL)
            .addAnimationsModifier(LivingMotions.SNEAK, Animations.BIPED_SNEAK_PISTOL)
            .addAnimationsModifier(LivingMotions.SWIM, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.FLOAT, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.FLY, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.MOUNT, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.SIT, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.CREATIVE_FLY, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.CREATIVE_IDLE, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.FALL, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.JUMP, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.RELOAD, Animations.BIPED_PISTOL_RELOAD)
            .addAnimationsModifier(LivingMotions.SHOT, Animations.BIPED_HOLD_PISTOL)
            .addAnimationsModifier(LivingMotions.AIM, Animations.BIPED_PISTOL_AIM)
            .zoomInType(ZoomInType.AIMING)
            .category(WeaponCategories.NOT_WEAPON);

    public static final Function<Item, Builder> RIFLE = item -> ((RangedWeaponCapability.Builder) RangedWeaponCapability.builder())
            .addAnimationsModifier(LivingMotions.IDLE, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.ANGRY, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.KNEEL, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.WALK, Animations.BIPED_WALK_RIFLE)
            .addAnimationsModifier(LivingMotions.CHASE, Animations.BIPED_WALK_RIFLE)
            .addAnimationsModifier(LivingMotions.RUN, Animations.BIPED_RUN_RIFLE)
            .addAnimationsModifier(LivingMotions.SNEAK, Animations.BIPED_SNEAK_RIFLE)
            .addAnimationsModifier(LivingMotions.SWIM, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.FLOAT, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.FLY, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.MOUNT, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.SIT, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.CREATIVE_FLY, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.CREATIVE_IDLE, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.FALL, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.JUMP, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.RELOAD, Animations.BIPED_RIFLE_RELOAD)
            .addAnimationsModifier(LivingMotions.SHOT, Animations.BIPED_HOLD_RIFLE)
            .addAnimationsModifier(LivingMotions.AIM, Animations.BIPED_RIFLE_AIM)
            .zoomInType(ZoomInType.AIMING)
            .category(WeaponCategories.NOT_WEAPON);

    @SubscribeEvent
    public static void onWeaponCapabilityPresetRegister(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(new ResourceLocation(EpicArtifice.MOD_ID, "pistol"), PISTOL);
        event.getTypeEntry().put(new ResourceLocation(EpicArtifice.MOD_ID, "rifle"), RIFLE);
    }
}
