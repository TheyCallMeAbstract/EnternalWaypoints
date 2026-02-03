package com.entwaypoints.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class SimpleSlider extends AbstractWidget {
    private final double min;
    private final double max;
    public double value;
    private final double step;
    private final Component prefix;
    private final Component suffix;
    private final Consumer<Double> onApply;

    public SimpleSlider(int x, int y, int width, int height, Component prefix, Component suffix, double min, double max, double currentValue, double step, Consumer<Double> onApply) {
        super(x, y, width, height, Component.empty());
        this.prefix = prefix;
        this.suffix = suffix;
        this.min = min;
        this.max = max;
        this.value = currentValue;
        this.step = step;
        this.onApply = onApply;
        this.updateMessage();
    }

    private void updateMessage() {
        String valStr = String.format("%.2f", value);
        this.setMessage(Component.empty().append(prefix).append(valStr).append(suffix));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }

    public void onClick(double mouseX, double mouseY) {
        this.setValueFromMouse(mouseX);
    }

    public void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        this.setValueFromMouse(mouseX);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible && this.isMouseOver(mouseX, mouseY) && button == 0) {
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            this.setValueFromMouse(mouseX);
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.active && this.visible && button == 0) {
            this.setValueFromMouse(mouseX);
            return true;
        }
        return false;
    }

    private void setValueFromMouse(double mouseX) {
        double d = (mouseX - (double)(this.getX() + 4)) / (double)(this.width - 8);
        double e = Mth.clamp(d, 0.0, 1.0);
        double newValue = min + e * (max - min);
        
        if (step > 0) {
            newValue = Math.round(newValue / step) * step;
        }
        
        this.value = Mth.clamp(newValue, min, max);
        this.updateMessage();
        this.onApply.accept(this.value);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw background
        graphics.fill(getX(), getY(), getX() + width, getY() + height, 0xFF000000);
        // Draw border
        int color = 0xFFFFFFFF;
        graphics.fill(getX(), getY(), getX() + width, getY() + 1, color); // Top
        graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, color); // Bottom
        graphics.fill(getX(), getY(), getX() + 1, getY() + height, color); // Left
        graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, color); // Right
        
        // Draw handle
        double d = (this.value - this.min) / (this.max - this.min);
        int handleX = this.getX() + (int)(d * (double)(this.width - 8));
        int handleY = this.getY();
        
        graphics.fill(handleX, handleY, handleX + 4, handleY + this.height, 0xFF00FF00); // Green handle
        
        // Draw text
        int textColor = this.active ? 16777215 : 10526880;
        this.renderScrollingString(graphics, Minecraft.getInstance().font, 2, textColor | Mth.ceil(this.alpha * 255.0F) << 24);
    }
}
