/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle.effects;

public final class FadeCurve {
    private FadeCurve() {
    }

    public static float alpha(float age, int lifetime, float fadeInTicks, float fadeOutPortion) {
        float fadeIn = Math.clamp(age / fadeInTicks, 0.0F, 1.0F);
        float fadeTicks = Math.max(1.0F, lifetime * fadeOutPortion);
        float remaining = Math.clamp((lifetime - age) / fadeTicks, 0.0F, 1.0F);
        float fadeOut = remaining * remaining * (3.0F - 2.0F * remaining);
        return fadeIn * fadeOut;
    }
}
