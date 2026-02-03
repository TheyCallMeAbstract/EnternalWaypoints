package com.entwaypoints.render;

import com.entwaypoints.data.Waypoint;
import com.entwaypoints.features.ChatWaypointManager;
import com.entwaypoints.features.DynamicWaypointSelector;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.Color;

import com.entwaypoints.mixin.client.BeaconRendererAccessor;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.resources.ResourceLocation;

import com.entwaypoints.features.PingWaypointManager;

public class WaypointRenderer {

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            renderWaypoints(context.matrices(), context.gameRenderer().getMainCamera().getPosition(), context.commandQueue());
        });
    }

    private static void renderWaypoints(PoseStack poseStack, Vec3 cameraPos, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector) {
        // Render chat waypoints
        for (Waypoint waypoint : ChatWaypointManager.getWaypoints()) {
            boolean isSelected = waypoint == DynamicWaypointSelector.getSelectedWaypoint();
            renderBeacon(poseStack, cameraPos, waypoint, isSelected, submitNodeCollector);
        }
        
        // Render preview waypoint
        Waypoint preview = PingWaypointManager.getPreviewWaypoint();
        if (preview != null) {
            renderBeacon(poseStack, cameraPos, preview, false, submitNodeCollector);
        }
    }

    private static void renderBeacon(PoseStack poseStack, Vec3 cameraPos, Waypoint waypoint, boolean isSelected, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector) {
        BlockPos pos = waypoint.getBlockPos();
        Color color = waypoint.getColor();
        
        poseStack.pushPose();
        // Translate to the CENTER of the block (0.5, 0, 0.5) relative to camera
        poseStack.translate(pos.getX() - cameraPos.x + 0.5, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z + 0.5);

        // Draw Box
        // Box is 1x1x1 centered at (0,0,0) now? No, AABB(0,0,0,1,1,1) is from corner.
        // If we translated to center, we should draw box from -0.5 to 0.5
        drawWireFrameBox(poseStack, new AABB(-0.5, 0, -0.5, 0.5, 1, 0.5), color);

        // Draw Beam
        drawBeam(poseStack, color, submitNodeCollector);

        // Draw Text
        drawText(poseStack, waypoint.getName(), isSelected, pos, cameraPos);

        poseStack.popPose();
    }

    private static void drawWireFrameBox(PoseStack poseStack, AABB aabb, Color color) {
        Tesselator tesselator = Tesselator.getInstance();
        // RenderType.lines() uses Mode.LINES and POSITION_COLOR_NORMAL (or similar)
        // We need to check format. RenderType.lines().format()
        
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
        
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = 1.0f;

        Matrix4f matrix = poseStack.last().pose();
        
        // Helper to add vertex
        // Note: POSITION_COLOR_NORMAL expects normal. But RenderType.lines() might use POSITION_COLOR.
        // Let's assume POSITION_COLOR for simplicity and use RenderType.lines() to draw.
        // Actually, RenderType.lines() uses DefaultVertexFormat.POSITION_COLOR_NORMAL usually.
        // Let's check RenderType.lines().format() if possible, or just use debugLineStrip.
        
        // Using RenderType.lines()
        // It expects Position, Color, Normal.
        
        addBoxVertices(buffer, matrix, aabb, r, g, b, a);

        try {
            MeshData mesh = buffer.buildOrThrow();
            RenderType.lines().draw(mesh);
        } catch (Exception e) {
            // Handle empty buffer or other errors
        }
    }
    
    private static void addBoxVertices(BufferBuilder buffer, Matrix4f matrix, AABB aabb, float r, float g, float b, float a) {
        // Bottom
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.minZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.maxZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.maxZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.minZ, r, g, b, a);

        // Top
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.minZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.maxZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.maxZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.minZ, r, g, b, a);

        // Sides
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.minZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.minZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.minZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.maxX, aabb.minY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.maxX, aabb.maxY, aabb.maxZ, r, g, b, a);
        
        vertex(buffer, matrix, aabb.minX, aabb.minY, aabb.maxZ, r, g, b, a);
        vertex(buffer, matrix, aabb.minX, aabb.maxY, aabb.maxZ, r, g, b, a);
    }
    
    private static void vertex(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float r, float g, float b, float a) {
        buffer.addVertex(matrix, (float)x, (float)y, (float)z).setColor(r, g, b, a).setNormal(0, 1, 0);
    }

    private static void drawBeam(PoseStack poseStack, Color color, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector) {
        // Manual beam rendering using RenderType.beaconBeam
        // This avoids the mixin issues and gives us full color control
        
        float[] colors = color.getRGBComponents(null);
        float r = colors[0];
        float g = colors[1];
        float b = colors[2];
        // Alpha is handled by the render type usually, but we can pass it if vertex format allows
        
        long time = Minecraft.getInstance().level.getGameTime();
        float rotation = (-time * 0.2f - (float)Math.floor(-time * 0.1f));
        
        // Outer beam (translucent)
        drawBeamSegment(poseStack, submitNodeCollector, BeaconRenderer.BEAM_LOCATION, r, g, b, 0.125f, 1, 256, rotation, 0.2f, 0.25f);
        
        // Inner beam (more opaque/white usually, but we'll use same color)
        drawBeamSegment(poseStack, submitNodeCollector, BeaconRenderer.BEAM_LOCATION, r, g, b, 1.0f, 1, 256, rotation, 0.2f, 0.2f);
    }

    private static void drawBeamSegment(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector, ResourceLocation texture, float r, float g, float b, float alpha, int yOffset, int height, float rotation, float innerRadius, float outerRadius) {
        // SubmitNodeCollector doesn't expose getBuffer directly in 1.21.10
        // It uses submitCustomGeometry for custom vertex drawing
        
        boolean translucent = alpha < 1.0f;
        RenderType renderType = RenderType.beaconBeam(texture, translucent);
        
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            
            float angleRad = rotation * (float)Math.PI / 180f;
            float cos = (float)Math.cos(angleRad);
            float sin = (float)Math.sin(angleRad);
            
            // Face 1 (0 deg)
            addQuadRotated(matrix, buffer, r, g, b, alpha, innerRadius, height, yOffset, cos, sin);
            
            // Face 2 (90 deg)
            addQuadRotated(matrix, buffer, r, g, b, alpha, innerRadius, height, yOffset, -sin, cos);
            
            // Face 3 (180 deg)
            addQuadRotated(matrix, buffer, r, g, b, alpha, innerRadius, height, yOffset, -cos, -sin);
            
            // Face 4 (270 deg)
            addQuadRotated(matrix, buffer, r, g, b, alpha, innerRadius, height, yOffset, sin, -cos);
        });
    }
    
    private static void addQuadRotated(Matrix4f matrix, VertexConsumer buffer, float r, float g, float b, float a, float radius, int height, float yOffset, float cos, float sin) {
        // Original quad is at z=radius, x from -radius to radius
        // We rotate this around Y axis
        
        float x1 = -radius;
        float x2 = radius;
        float z = radius;
        
        // Rotate (x, z)
        // x' = x*cos - z*sin
        // z' = x*sin + z*cos
        
        float x1_rot = x1 * cos - z * sin;
        float z1_rot = x1 * sin + z * cos;
        
        float x2_rot = x2 * cos - z * sin;
        float z2_rot = x2 * sin + z * cos;
        
        // Normal is (0, 0, 1) rotated
        float nx = -sin; // 0*cos - 1*sin
        float nz = cos;  // 0*sin + 1*cos
        
        // Bottom Left
        buffer.addVertex(matrix, x1_rot, yOffset, z1_rot)
              .setColor(r, g, b, a)
              .setUv(0, 1)
              .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
              .setLight(15728880)
              .setNormal(nx, 0, nz);
              
        // Bottom Right
        buffer.addVertex(matrix, x2_rot, yOffset, z2_rot)
              .setColor(r, g, b, a)
              .setUv(1, 1)
              .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
              .setLight(15728880)
              .setNormal(nx, 0, nz);

        // Top Right
        buffer.addVertex(matrix, x2_rot, yOffset + height, z2_rot)
              .setColor(r, g, b, a)
              .setUv(1, 0)
              .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
              .setLight(15728880)
              .setNormal(nx, 0, nz);

        // Top Left
        buffer.addVertex(matrix, x1_rot, yOffset + height, z1_rot)
              .setColor(r, g, b, a)
              .setUv(0, 0)
              .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
              .setLight(15728880)
              .setNormal(nx, 0, nz);
    }

    private static void drawText(PoseStack poseStack, String text, boolean isSelected, BlockPos pos, Vec3 cameraPos) {
        Minecraft mc = Minecraft.getInstance();
        double distance = Math.sqrt(pos.distToCenterSqr(cameraPos));
        
        String label = text + String.format(" (%.0fm)", distance);
        if (isSelected) {
            label = "> " + label + " <";
        }

        poseStack.pushPose();
        // Text is already translated by renderBeacon to center (0.5, 0, 0.5)
        // We just need to move it up
        poseStack.translate(0, 1.5, 0); 
        poseStack.mulPose(mc.gameRenderer.getMainCamera().rotation());
        poseStack.scale(-0.025f, -0.025f, 0.025f);
        
        float scale = (float) Math.max(1.0, distance / 10.0);
        poseStack.scale(scale, scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        int color = 0xFFFFFFFF;
        
        mc.font.drawInBatch(label, -mc.font.width(label) / 2f, 0, color, false, matrix, mc.renderBuffers().bufferSource(), Font.DisplayMode.NORMAL, 0, 15728880);
        
        poseStack.popPose();
    }
}
