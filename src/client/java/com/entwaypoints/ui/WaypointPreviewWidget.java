package com.entwaypoints.ui;

import com.entwaypoints.config.EnhancedWaypointConfig;
import com.entwaypoints.render.WaypointRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

import java.awt.Color;

public class WaypointPreviewWidget extends AbstractWidget {
    private final EnhancedWaypointConfig config;
    private float rotation = 0;

    public WaypointPreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.literal("Preview"));
        this.config = EnhancedWaypointConfig.getInstance();
    }

    public void updateConfig() {
        // Config is singleton, so we just need to trigger a repaint if needed
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw background
        graphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFF000000);
        
        // Draw border manually
        int color = 0xFFFFFFFF;
        graphics.fill(getX(), getY(), getX() + width, getY() + 1, color); // Top
        graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, color); // Bottom
        graphics.fill(getX(), getY(), getX() + 1, getY() + height, color); // Left
        graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, color); // Right

        // Setup 3D rendering
        PoseStack poseStack = new PoseStack();
        
        // Clip to widget area (scissor)
        graphics.enableScissor(getX(), getY(), getX() + width, getY() + height);

        try {
            // Center in widget
            poseStack.translate(getX() + width / 2.0, getY() + height / 2.0 + 40, 100);
            
            // Scale up
            float zoom = 40.0f;
            poseStack.scale(zoom, -zoom, zoom);
            
            // Rotate
            if (config.ui.autoRotatePreview) {
                rotation += partialTick * config.ui.previewRotationSpeed;
            }
            
            // Isometric-ish view
            poseStack.mulPose(new Quaternionf().rotationX((float) Math.toRadians(30)));
            poseStack.mulPose(new Quaternionf().rotationY((float) Math.toRadians(rotation)));

            // Draw Beacon
            drawPreviewBeacon(poseStack, Minecraft.getInstance().renderBuffers().bufferSource());
            
        } finally {
            graphics.disableScissor();
        }
    }

    private void drawPreviewBeacon(PoseStack poseStack, MultiBufferSource bufferSource) {
        // Use config values
        EnhancedWaypointConfig.BeaconAppearance appearance = config.beaconAppearance;
        
        // Draw Frame (Box)
        if (appearance.frameEnabled) {
            float w = appearance.frameWidth / 2.0f;
            float h = appearance.frameHeight;
            float d = appearance.frameDepth / 2.0f;
            
            AABB aabb = new AABB(-w, 0, -d, w, h, d);
            Color color = new Color(0, 255, 255, (int)(appearance.frameOpacity * 255)); // Cyan default
            
            WaypointRenderer.drawWireFrameBoxPublic(poseStack, bufferSource, aabb, color);
        }

        // Draw Beam
        if (appearance.beamEnabled) {
            Color color = new Color(0, 255, 255, (int)(appearance.beamOpacity * 255));
            
            WaypointRenderer.drawBeamPublic(poseStack, bufferSource, color, appearance.beamHeight, appearance.beamInnerRadius, appearance.beamOuterRadius);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        // No narration needed
    }
}
