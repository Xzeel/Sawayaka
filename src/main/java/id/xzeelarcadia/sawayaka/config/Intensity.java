/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.config;

public enum Intensity {
    LOW,
    MEDIUM,
    HIGH;

    public int pick(int low, int medium, int high) {
        return switch (this) {
            case LOW -> low;
            case MEDIUM -> medium;
            case HIGH -> high;
        };
    }

    public Intensity next() {
        return switch (this) {
            case LOW -> MEDIUM;
            case MEDIUM -> HIGH;
            case HIGH -> LOW;
        };
    }
}
