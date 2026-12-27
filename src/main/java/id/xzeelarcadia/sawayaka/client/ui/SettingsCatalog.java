/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import java.net.URI;
import java.util.List;

final class SettingsCatalog {
    private SettingsCatalog() {
    }

    static List<SettingRow> rows(SettingsTab tab, String version, Runnable reload) {
        return switch (tab) {
            case GENERAL -> general(reload);
            case BLOCKS -> blocks();
            case ENTITIES -> entities();
            case PLAYER -> player();
            case VISUAL -> visual();
            case SOUNDS -> sounds();
            case ABOUT -> about(version);
        };
    }

    private static List<SettingRow> general(Runnable reload) {
        return List.of(
                SettingRow.Choice.language(),
                new SettingRow.Toggle("particle_culling", c -> c.particleCulling, (c, v) -> c.particleCulling = v),
                new SettingRow.Toggle("occlusion_culling", c -> c.particleOcclusionCulling,
                        (c, v) -> c.particleOcclusionCulling = v),
                SettingRow.Slider.of("render_distance", 8, 64, 1,
                        c -> c.particleRenderDistance, (c, v) -> c.particleRenderDistance = (int) v),
                new SettingRow.Note("fade_note", List.of()),
                new SettingRow.Action("reload", "sawayaka.button.reload", reload));
    }

    private static List<SettingRow> blocks() {
        return List.of(
                new SettingRow.Toggle("fire_sparks", c -> c.fireSparks, (c, v) -> c.fireSparks = v),
                SettingRow.Choice.intensity("fire_sparks_intensity",
                        c -> c.fireSparksIntensity, (c, v) -> c.fireSparksIntensity = v),
                new SettingRow.Toggle("lava_sparks", c -> c.lavaSparks, (c, v) -> c.lavaSparks = v),
                new SettingRow.Toggle("glowstone_dust", c -> c.glowstoneDust, (c, v) -> c.glowstoneDust = v),
                new SettingRow.Toggle("redstone_dust", c -> c.redstoneDust, (c, v) -> c.redstoneDust = v),
                SettingRow.Slider.of("dust_interval", 5, 200, 5,
                        c -> c.dustEmissionInterval, (c, v) -> c.dustEmissionInterval = (int) v),
                new SettingRow.Toggle("smoke_textures", c -> c.updatedSmokeTextures,
                        (c, v) -> c.updatedSmokeTextures = v));
    }

    private static List<SettingRow> entities() {
        return List.of(
                new SettingRow.Toggle("slime_trail", c -> c.slimeTrail, (c, v) -> c.slimeTrail = v),
                SettingRow.Choice.intensity("slime_trail_density",
                        c -> c.slimeTrailDensity, (c, v) -> c.slimeTrailDensity = v),
                new SettingRow.Toggle("allay_magic", c -> c.allayMagic, (c, v) -> c.allayMagic = v),
                new SettingRow.Toggle("vex_magic", c -> c.vexMagic, (c, v) -> c.vexMagic = v),
                new SettingRow.Toggle("sheep_fluff", c -> c.sheepFluff, (c, v) -> c.sheepFluff = v),
                SettingRow.Choice.intensity("sheep_fluff_amount",
                        c -> c.sheepFluffAmount, (c, v) -> c.sheepFluffAmount = v),
                new SettingRow.Toggle("burning_effects", c -> c.burningEntityEffects,
                        (c, v) -> c.burningEntityEffects = v),
                SettingRow.Choice.intensity("burning_intensity",
                        c -> c.burningIntensity, (c, v) -> c.burningIntensity = v),
                new SettingRow.Toggle("running_dust", c -> c.runningDustClouds, (c, v) -> c.runningDustClouds = v),
                new SettingRow.Toggle("running_dust_sprint", c -> c.runningDustOnlySprint,
                        (c, v) -> c.runningDustOnlySprint = v),
                new SettingRow.Toggle("landing_dust", c -> c.landingDustClouds, (c, v) -> c.landingDustClouds = v),
                SettingRow.Choice.intensity("landing_intensity",
                        c -> c.landingDustIntensity, (c, v) -> c.landingDustIntensity = v),
                SettingRow.Slider.of("landing_min_fall", 1.0, 16.0, 0.5,
                        c -> c.landingDustMinFall, (c, v) -> c.landingDustMinFall = v));
    }

    private static List<SettingRow> player() {
        return List.of(
                new SettingRow.Toggle("heartbeat", c -> c.lowHealthHeartbeat, (c, v) -> c.lowHealthHeartbeat = v),
                SettingRow.Slider.of("health_threshold", 1, 10, 1,
                        c -> c.lowHealthThresholdHearts, (c, v) -> c.lowHealthThresholdHearts = (int) v),
                new SettingRow.Toggle("hunger_growl", c -> c.lowHungerGrowl, (c, v) -> c.lowHungerGrowl = v),
                SettingRow.Slider.of("hunger_threshold", 1, 19, 1,
                        c -> c.lowHungerThreshold, (c, v) -> c.lowHungerThreshold = (int) v),
                SettingRow.Slider.of("growl_min", 4, 120, 1, c -> c.growlIntervalMinSeconds, (c, v) -> {
                    c.growlIntervalMinSeconds = (int) v;
                    c.growlIntervalMaxSeconds = Math.max(c.growlIntervalMaxSeconds, c.growlIntervalMinSeconds);
                }),
                SettingRow.Slider.of("growl_max", 4, 120, 1, c -> c.growlIntervalMaxSeconds, (c, v) -> {
                    c.growlIntervalMaxSeconds = (int) v;
                    c.growlIntervalMinSeconds = Math.min(c.growlIntervalMinSeconds, c.growlIntervalMaxSeconds);
                }),
                new SettingRow.Toggle("sleep_z", c -> c.sleepingZParticles, (c, v) -> c.sleepingZParticles = v),
                new SettingRow.Toggle("snore", c -> c.sleepingSnoreSound, (c, v) -> c.sleepingSnoreSound = v));
    }

    private static List<SettingRow> visual() {
        return List.of(
                new SettingRow.Toggle("portal_sparkle", c -> c.portalSparkle, (c, v) -> c.portalSparkle = v),
                new SettingRow.Toggle("nether_portal_sparkle", c -> c.netherPortalSparkle,
                        (c, v) -> c.netherPortalSparkle = v),
                new SettingRow.Toggle("end_portal_sparkle", c -> c.endPortalSparkle,
                        (c, v) -> c.endPortalSparkle = v),
                new SettingRow.Toggle("ender_eye_sparkle", c -> c.enderEyeSparkle,
                        (c, v) -> c.enderEyeSparkle = v),
                new SettingRow.Toggle("item_spark", c -> c.droppedItemSpark, (c, v) -> c.droppedItemSpark = v),
                SettingRow.Choice.intensity("item_spark_intensity",
                        c -> c.droppedItemSparkIntensity, (c, v) -> c.droppedItemSparkIntensity = v),
                new SettingRow.Toggle("mob_head_shaders", c -> c.mobHeadShaders, (c, v) -> c.mobHeadShaders = v),
                new SettingRow.Toggle("health_pulse", c -> c.lowHealthPulse, (c, v) -> c.lowHealthPulse = v));
    }

    private static List<SettingRow> sounds() {
        return List.of(
                SettingRow.Slider.volume("master_volume", c -> c.masterVolume, (c, v) -> c.masterVolume = v),
                SettingRow.Slider.volume("snore_volume", c -> c.snoreVolume, (c, v) -> c.snoreVolume = v),
                SettingRow.Slider.volume("heartbeat_volume", c -> c.heartbeatVolume, (c, v) -> c.heartbeatVolume = v),
                SettingRow.Slider.volume("growl_volume", c -> c.growlVolume, (c, v) -> c.growlVolume = v),
                SettingRow.Slider.volume("spark_volume", c -> c.sparkVolume, (c, v) -> c.sparkVolume = v),
                SettingRow.Slider.volume("ui_volume", c -> c.uiClickVolume, (c, v) -> c.uiClickVolume = v));
    }

    private static List<SettingRow> about(String version) {
        return List.of(
                new SettingRow.Note("about_mod", List.of(version)),
                new SettingRow.Note("about_authors", List.of()),
                new SettingRow.Note("about_license", List.of()),
                link("donate", "sawayaka.button.donate", "https://sociabuzz.com/xzeelarcadia"),
                link("discord", "sawayaka.button.discord", "https://discord.gg/UF8dSpCkFa"),
                link("report_bug", "sawayaka.button.report", "https://github.com/Xzeel/Sawayaka/issues"),
                link("subtle_effects", "sawayaka.button.open", "https://github.com/MincraftEinstein/SubtleEffects"),
                link("aurae", "sawayaka.button.open", "https://github.com/ChorusTeam/Aurae"));
    }

    private static SettingRow link(String key, String buttonKey, String url) {
        return new SettingRow.Link(key, buttonKey, URI.create(url));
    }
}
