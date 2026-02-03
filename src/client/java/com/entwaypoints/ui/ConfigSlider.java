package com.entwaypoints.ui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ConfigSlider extends AbstractSliderButton {
    private final double min;
    private final double max;
    private final double step;
    private final Component prefix;
    private final Component suffix;
    private final Consumer<Double> onApply;

    public ConfigSlider(int x, int y, int width, int height, 
                       Component prefix, Component suffix,
                       double min, double max, double currentValue, double step, 
                       Consumer<Double> onApply) {
        super(x, y, width, height, Component.empty(), currentValue / max);
        this.min = min;
        this.max = max;
        this.step = step;
        this.prefix = prefix;
        this.suffix = suffix;
        this.onApply = onApply;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        double currentValue = getCurrentValue();
        String valStr = String.format("%.2f", currentValue);
        setMessage(Component.empty().append(prefix).append(valStr).append(suffix));
    }

    @Override
    protected void applyValue() {
        double currentValue = getCurrentValue();
        onApply.accept(currentValue);
    }

    public double getCurrentValue() {
        double value = min + (this.value * (max - min));
        if (step > 0) {
            value = Math.round(value / step) * step;
        }
        return Math.max(min, Math.min(max, value));
    }

    public void setValue(double newValue) {
        double clamped = Math.max(min, Math.min(max, newValue));
        this.value = (clamped - min) / (max - min);
        updateMessage();
    }
}
