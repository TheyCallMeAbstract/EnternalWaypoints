package com.entwaypoints.data;

import net.minecraft.core.BlockPos;
import java.awt.Color;

public class Waypoint {
    private final String name;
    private final BlockPos blockPos;
    private final Color color;
    private final long duration;
    private final long timeAdded;

    public Waypoint(String name, BlockPos blockPos, Color color, long duration) {
        this.name = name;
        this.blockPos = blockPos;
        this.color = color;
        this.duration = duration;
        this.timeAdded = System.currentTimeMillis();
    }

    public String getName() {
        return name;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public Color getColor() {
        return color;
    }

    public long getDuration() {
        return duration;
    }

    public long getTimeAdded() {
        return timeAdded;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > timeAdded + duration;
    }
}
