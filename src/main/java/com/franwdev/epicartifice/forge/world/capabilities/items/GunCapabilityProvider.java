package com.franwdev.epicartifice.forge.world.capabilities.items;

import com.franwdev.epicartifice.EpicArtifice;
import io.redspace.irons_artifice.gun.ArmPoseKind;
import io.redspace.irons_artifice.item.GunItem;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

@EventBusSubscriber(modid = EpicArtifice.MOD_ID, bus = Bus.FORGE)
public class GunCapabilityProvider implements ICapabilityProvider, NonNullSupplier<CapabilityItem> {
    private static final ResourceLocation CAPABILITY_ID = new ResourceLocation(EpicArtifice.MOD_ID, "weapon_cap");
    private final LazyOptional<CapabilityItem> optional = LazyOptional.of(this);
    private final CapabilityItem capability;

    public GunCapabilityProvider(GunItem gunItem) {
        ArmPoseKind pose = gunItem.getGun().armPoseKind();
        this.capability = switch (pose) {
            case PISTOL -> GunCapabilityPresets.PISTOL.apply(gunItem).build();
            case RIFLE -> GunCapabilityPresets.RIFLE.apply(gunItem).build();
        };
    }

    @SubscribeEvent
    public static void onAttachCapabilitiesToItemStack(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (stack == null || stack.isEmpty()) {
            return;
        }

        Item item = stack.getItem();
        if (item instanceof GunItem gunItem) {
            GunCapabilityProvider provider = new GunCapabilityProvider(gunItem);
            if (provider.hasCapability()) {
                event.addCapability(CAPABILITY_ID, provider);
            }
        }
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == EpicFightCapabilities.CAPABILITY_ITEM ? this.optional.cast() : LazyOptional.empty();
    }

    @NotNull
    @Override
    public CapabilityItem get() {
        return this.capability;
    }

    public boolean hasCapability() {
        return this.capability != null;
    }
}
