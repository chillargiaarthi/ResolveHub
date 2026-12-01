package com.resolvehub.entity.enums;

public enum Priority {
    LOW(1.5),
    MEDIUM(1.0),
    HIGH(0.5),
    URGENT(0.25);

    private final double slaMultiplier;

    Priority(double slaMultiplier) {
        this.slaMultiplier = slaMultiplier;
    }

    public double getSlaMultiplier() {
        return slaMultiplier;
    }
}
