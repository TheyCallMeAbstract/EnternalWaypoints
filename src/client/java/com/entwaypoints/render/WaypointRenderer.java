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

public class WaypointRenderer {

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            renderWaypoints(context.matrices(), context.gameRenderer().getMainCamera().getPosition());
        });
    }

    private static void renderWaypoints(PoseStack poseStack, Vec3 cameraPos) {
        for (Waypoint waypoint : ChatWaypointManager.getWaypoints()) {
            boolean isSelected = waypoint == DynamicWaypointSelector.getSelectedWaypoint();
            renderBeacon(poseStack, cameraPos, waypoint, isSelected);
        }
    }

    private static void renderBeacon(PoseStack poseStack, Vec3 cameraPos, Waypoint waypoint, boolean isSelected) {
        BlockPos pos = waypoint.getBlockPos();
        Color color = waypoint.getColor();
        
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);

        // Draw Box
        drawWireFrameBox(poseStack, new AABB(0, 0, 0, 1, 1, 1), color);

        // Draw Beam
        drawBeam(poseStack, color);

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

    private static void drawBeam(PoseStack poseStack, Color color) {
        Tesselator tesselator = Tesselator.getInstance();
        
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = 0.5f; // Semi-transparent

        Matrix4f matrix = poseStack.last().pose();
        
        // Draw a vertical line
        BufferBuilder lineBuffer = tesselator.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
        vertex(lineBuffer, matrix, 0.5, 0, 0.5, r, g, b, a);
        vertex(lineBuffer, matrix, 0.5, 256, 0.5, r, g, b, a);
        
        try {
            MeshData mesh = lineBuffer.buildOrThrow();
            RenderType.lines().draw(mesh);
        } catch (Exception e) {}
    }

    private static void drawText(PoseStack poseStack, String text, boolean isSelected, BlockPos pos, Vec3 cameraPos) {
        Minecraft mc = Minecraft.getInstance();
        double distance = Math.sqrt(pos.distToCenterSqr(cameraPos));
        
        String label = text + String.format(" (%.0fm)", distance);
        if (isSelected) {
            label = "> " + label + " <";
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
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
