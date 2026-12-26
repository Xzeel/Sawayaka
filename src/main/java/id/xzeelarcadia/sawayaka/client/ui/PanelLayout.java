/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

record PanelLayout(int left, int top, int width, int height) {
    static final int HEADER = 24;
    static final int TABS = 20;
    static final int FOOTER = 30;
    static final int PADDING = 10;

    static PanelLayout of(int screenWidth, int screenHeight) {
        int width = Math.min(440, screenWidth - 12);
        int height = Math.min(290, screenHeight - 12);
        return new PanelLayout((screenWidth - width) / 2, (screenHeight - height) / 2, width, height);
    }

    Area tab(int index, int count) {
        int usable = width - PADDING * 2;
        int from = left + PADDING + usable * index / count;
        int to = left + PADDING + usable * (index + 1) / count;
        return new Area(from, top + HEADER, to - from, TABS);
    }

    Area content() {
        return new Area(left + PADDING, top + HEADER + TABS + 4, width - PADDING * 2,
                height - HEADER - TABS - FOOTER - 4);
    }

    Area reset() {
        return new Area(left + PADDING, top + height - FOOTER + 6, 110, 18);
    }

    Area done() {
        return new Area(left + width - PADDING - 80, top + height - FOOTER + 6, 80, 18);
    }
}
