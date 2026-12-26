/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.config;

public final class SawayakaConfig {
    private static final int CURRENT_VERSION = 2;

    public int configVersion;
    public Language language = Language.ENGLISH;
    public boolean particleCulling = true;
    public boolean particleOcclusionCulling = false;
    public int particleRenderDistance = 32;

    public boolean fireSparks = true;
    public boolean lavaSparks = false;
    public Intensity fireSparksIntensity = Intensity.MEDIUM;
    public boolean glowstoneDust = true;
    public boolean redstoneDust = true;
    public int dustEmissionInterval = 20;
    public boolean updatedSmokeTextures = true;

    public boolean slimeTrail = true;
    public Intensity slimeTrailDensity = Intensity.HIGH;
    public boolean allayMagic = true;
    public boolean vexMagic = true;
    public boolean sheepFluff = true;
    public Intensity sheepFluffAmount = Intensity.MEDIUM;
    public boolean burningEntityEffects = true;
    public Intensity burningIntensity = Intensity.MEDIUM;
    public boolean runningDustClouds = true;
    public boolean runningDustOnlySprint = true;
    public boolean landingDustClouds = true;
    public double landingDustMinFall = 2.5;
    public Intensity landingDustIntensity = Intensity.HIGH;

    public boolean portalSparkle = true;
    public boolean endPortalSparkle = true;
    public boolean netherPortalSparkle = true;
    public boolean enderEyeSparkle = true;
    public boolean droppedItemSpark = true;
    public Intensity droppedItemSparkIntensity = Intensity.MEDIUM;

    public boolean sleepingZParticles = true;
    public boolean sleepingSnoreSound = true;
    public boolean lowHealthHeartbeat = true;
    public boolean lowHealthPulse = false;
    public int lowHealthThresholdHearts = 3;
    public boolean lowHungerGrowl = true;
    public int lowHungerThreshold = 3;
    public int growlIntervalMinSeconds = 12;
    public int growlIntervalMaxSeconds = 18;

    public boolean mobHeadShaders = true;

    public double masterVolume = 1.0;
    public double snoreVolume = 0.35;
    public double heartbeatVolume = 0.6;
    public double growlVolume = 0.5;
    public double sparkVolume = 0.25;
    public double uiClickVolume = 0.6;

    public void sanitize() {
        migrate();
        language = language == null ? Language.ENGLISH : language;
        uiClickVolume = bounded(uiClickVolume, 0.0, 1.0, 0.6);
        landingDustIntensity = orMedium(landingDustIntensity);
        droppedItemSparkIntensity = orMedium(droppedItemSparkIntensity);
        particleRenderDistance = Math.clamp(particleRenderDistance, 8, 64);
        dustEmissionInterval = Math.clamp(dustEmissionInterval, 5, 200);
        landingDustMinFall = bounded(landingDustMinFall, 1.0, 16.0, 2.5);
        lowHealthThresholdHearts = Math.clamp(lowHealthThresholdHearts, 1, 10);
        lowHungerThreshold = Math.clamp(lowHungerThreshold, 1, 19);
        growlIntervalMinSeconds = Math.clamp(growlIntervalMinSeconds, 4, 120);
        growlIntervalMaxSeconds = Math.clamp(growlIntervalMaxSeconds, growlIntervalMinSeconds, 120);
        masterVolume = bounded(masterVolume, 0.0, 1.0, 1.0);
        snoreVolume = bounded(snoreVolume, 0.0, 1.0, 0.35);
        heartbeatVolume = bounded(heartbeatVolume, 0.0, 1.0, 0.6);
        growlVolume = bounded(growlVolume, 0.0, 1.0, 0.5);
        sparkVolume = bounded(sparkVolume, 0.0, 1.0, 0.25);
        fireSparksIntensity = orMedium(fireSparksIntensity);
        slimeTrailDensity = orMedium(slimeTrailDensity);
        sheepFluffAmount = orMedium(sheepFluffAmount);
        burningIntensity = orMedium(burningIntensity);
    }

    private void migrate() {
        if (configVersion < CURRENT_VERSION) {
            if (slimeTrailDensity == Intensity.MEDIUM) {
                slimeTrailDensity = Intensity.HIGH;
            }
            configVersion = CURRENT_VERSION;
        }
    }

    private static double bounded(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }

    private static Intensity orMedium(Intensity value) {
        return value == null ? Intensity.MEDIUM : value;
    }
}
