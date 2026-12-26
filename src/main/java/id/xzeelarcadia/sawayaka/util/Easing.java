/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.util;

public final class Easing {
    private Easing() {
    }

    public static float easeOutCubic(float t) {
        float inverse = 1.0F - Math.clamp(t, 0.0F, 1.0F);
        return 1.0F - inverse * inverse * inverse;
    }

    public static float easeOutBack(float t, float overshoot) {
        float shifted = Math.clamp(t, 0.0F, 1.0F) - 1.0F;
        return 1.0F + (overshoot + 1.0F) * shifted * shifted * shifted + overshoot * shifted * shifted;
    }

    public static float easeInCubic(float t) {
        float clamped = Math.clamp(t, 0.0F, 1.0F);
        return clamped * clamped * clamped;
    }
}
