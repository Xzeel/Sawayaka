/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import java.util.Locale;

enum SettingsTab {
    GENERAL,
    BLOCKS,
    ENTITIES,
    PLAYER,
    VISUAL,
    SOUNDS,
    ABOUT;

    String titleKey() {
        return "sawayaka.tab." + name().toLowerCase(Locale.ROOT);
    }
}
