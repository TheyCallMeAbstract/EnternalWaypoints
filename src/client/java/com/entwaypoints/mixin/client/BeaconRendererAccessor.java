package com.entwaypoints.mixin.client;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import com.mojang.blaze3d.vertex.PoseStack;

@Mixin(BeaconRenderer.class)
public interface BeaconRendererAccessor {
    @Invoker("submitBeaconBeam")
    static void invokeSubmitBeaconBeam(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, ResourceLocation resourceLocation, float f, float g, int i, int j, int k, float h, float l) {
        throw new AssertionError();
    }
}
