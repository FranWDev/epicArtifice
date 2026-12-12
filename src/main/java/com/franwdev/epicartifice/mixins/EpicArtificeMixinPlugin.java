package com.franwdev.epicartifice.mixins;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class EpicArtificeMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (FMLEnvironment.dist.isDedicatedServer()) {
            if (mixinClassName.contains("ControlEngineMixin")
                    || mixinClassName.contains("LocalPlayerPatchMixin")
                    || mixinClassName.contains("DiscreteInputActionTriggerMixin")
                    || mixinClassName.contains("LocalPlayerSwingMixin")
                    || mixinClassName.contains("SkillContainerMixin")
                    || mixinClassName.contains("RenderEngineMixin")
                    || mixinClassName.contains("ItemInHandRendererAccessor")
                    || mixinClassName.contains("EpicFightCameraAPIMixin")
                    || mixinClassName.contains("ItemInHandLayerEntityTrackerMixin")
                    || mixinClassName.contains("RenderItemBaseEntityTrackerMixin")) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
