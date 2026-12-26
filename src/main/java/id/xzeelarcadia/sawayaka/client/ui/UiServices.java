/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.sound.SawayakaSounds;
import id.xzeelarcadia.sawayaka.util.Localizer;

public record UiServices(ConfigManager configs, Localizer localizer, SawayakaSounds sounds, String version,
                         Runnable onClosed) {
}
