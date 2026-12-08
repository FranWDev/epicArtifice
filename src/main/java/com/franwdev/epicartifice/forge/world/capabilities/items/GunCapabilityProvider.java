package com.franwdev.epicartifice.forge.world.capabilities.items;

import io.redspace.irons_artifice.gun.ArmPoseKind;
import io.redspace.irons_artifice.item.GunItem;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

public class GunCapabilityProvider implements ICapabilityProvider<ItemStack, Void, CapabilityItem> {
    public static final GunCapabilityProvider INSTANCE = new GunCapabilityProvider();
    private final Map<Item, CapabilityItem> cache = new ConcurrentHashMap<>();

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof GunItem) {
                event.registerItem(EpicFightCapabilities.CAPABILITY_ITEM, INSTANCE, item);
            }
        });
    }

    @Override
    public @Nullable CapabilityItem getCapability(ItemStack itemStack, Void context) {
        Item item = itemStack.getItem();
        if (!(item instanceof GunItem)) {
            return null;
        }

        return cache.computeIfAbsent(item, this::buildCapability);
    }

    private CapabilityItem buildCapability(Item item) {
        GunItem gunItem = (GunItem) item;
        ArmPoseKind pose = gunItem.getGun().armPoseKind();
        return switch (pose) {
            case PISTOL -> GunCapabilityPresets.PISTOL.apply(item).build();
            case RIFLE -> GunCapabilityPresets.RIFLE.apply(item).build();
        };
    }
}
