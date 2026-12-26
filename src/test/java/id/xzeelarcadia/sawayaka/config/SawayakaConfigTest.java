/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SawayakaConfigTest {
    @Test
    void sanitizeClampsOutOfRangeValues() {
        SawayakaConfig config = new SawayakaConfig();
        config.particleRenderDistance = 500;
        config.growlIntervalMinSeconds = 60;
        config.growlIntervalMaxSeconds = 10;
        config.masterVolume = Double.NaN;
        config.burningIntensity = null;

        config.sanitize();

        assertEquals(64, config.particleRenderDistance);
        assertEquals(60, config.growlIntervalMaxSeconds);
        assertEquals(1.0, config.masterVolume);
        assertEquals(Intensity.MEDIUM, config.burningIntensity);
    }

    @Test
    void migratesOldTrailDensityOnlyOnce() {
        SawayakaConfig config = new SawayakaConfig();
        config.slimeTrailDensity = Intensity.MEDIUM;

        config.sanitize();
        assertEquals(Intensity.HIGH, config.slimeTrailDensity);

        config.slimeTrailDensity = Intensity.MEDIUM;
        config.sanitize();
        assertEquals(Intensity.MEDIUM, config.slimeTrailDensity);
    }
}
