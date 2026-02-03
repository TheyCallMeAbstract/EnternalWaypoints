package com.entwaypoints.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class SimpleSlider extends Button {
    private final double min;
    private final double max;
    public double value;
    private final double step;
    private final Component prefix;
    private final Component suffix;
    private final Consumer<Double> onApply;
    private boolean isDragging = false;

    public SimpleSlider(int x, int y, int width, int height, Component prefix, Component suffix, 
                       double min, double max, double currentValue, double step, Consumer<Double> onApply) {
        super(x, y, width, height, Component.empty(), 
              button -> {
                  // When button is pressed, update value based on mouse position
                  double mouseX = Minecraft.getInstance().mouseHandler.xpos() * 
                                  Minecraft.getInstance().getWindow().getGuiScaledWidth() / 
                                  Minecraft.getInstance().getWindow().getScreenWidth();
                  if (button instanceof SimpleSlider slider) {
                      slider.setValueFromMouse(mouseX);
                  }
              },
              DEFAULT_NARRATION);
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

    public void setValueFromMouse(double mouseX) {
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
        int color = this.isHovered() ? 0xFFFFFF00 : 0xFFFFFFFF; // Yellow when hovered
        graphics.fill(getX(), getY(), getX() + width, getY() + 1, color); // Top
        graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, color); // Bottom
        graphics.fill(getX(), getY(), getX() + 1, getY() + height, color); // Left
        graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, color); // Right
        
        // Draw handle
        double d = (this.value - this.min) / (this.max - this.min);
        int handleX = this.getX() + (int)(d * (double)(this.width - 8));
        int handleY = this.getY();
        
        int handleColor = isDragging ? 0xFF00FFFF : 0xFF00FF00; // Cyan when dragging, green normally
        graphics.fill(handleX, handleY, handleX + 4, handleY + this.height, handleColor);
        
        // Draw text
        int textColor = this.active ? 16777215 : 10526880;
        this.renderScrollingString(graphics, Minecraft.getInstance().font, 2, textColor | Mth.ceil(this.alpha * 255.0F) << 24);
    }
}
