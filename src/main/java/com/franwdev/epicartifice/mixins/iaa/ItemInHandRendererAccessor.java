package com.franwdev.epicartifice.mixins.iaa;

import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemInHandRenderer.class)
public interface ItemInHandRendererAccessor {
    @Accessor(value = "mainHandHeight")
    void setMainHandHeight(float height);

    @Accessor(value = "oMainHandHeight")
    void setOMainHandHeight(float height);

    @Accessor(value = "offHandHeight")
    void setOffHandHeight(float height);

    @Accessor(value = "oOffHandHeight")
    void setOOffHandHeight(float height);
}
