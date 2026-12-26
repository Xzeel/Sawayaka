/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.util;

public final class Colors {
    private Colors() {
    }

    public static int withAlpha(int rgb, float alpha) {
        return Math.clamp(Math.round(alpha * 255.0F), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    public static int mix(int from, int to, float ratio) {
        float t = Math.clamp(ratio, 0.0F, 1.0F);
        int red = channel(from >> 16, to >> 16, t);
        int green = channel(from >> 8, to >> 8, t);
        int blue = channel(from, to, t);
        return red << 16 | green << 8 | blue;
    }

    private static int channel(int from, int to, float t) {
        int start = from & 0xFF;
        return Math.round(start + ((to & 0xFF) - start) * t);
    }
}
