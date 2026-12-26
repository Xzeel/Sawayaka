/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle.effects;

public record ParticleStyle(
        int minLifetime,
        int maxLifetime,
        float minSize,
        float maxSize,
        float gravity,
        float friction,
        boolean glowing,
        boolean collides,
        boolean animated,
        boolean cullable
) {
}
