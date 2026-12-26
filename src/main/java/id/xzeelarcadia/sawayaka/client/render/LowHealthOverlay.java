/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.render;

import id.xzeelarcadia.sawayaka.effect.HeartbeatEffect;
import id.xzeelarcadia.sawayaka.util.Colors;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.NullMarked;

public final class LowHealthOverlay implements HudElement {
    private static final int BANDS = 14;
    private static final int BAND_SIZE = 3;

    private final HeartbeatEffect heartbeat;

    public LowHealthOverlay(HeartbeatEffect heartbeat) {
        this.heartbeat = heartbeat;
    }

    @NullMarked
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        float strength = heartbeat.pulseStrength(deltaTracker.getGameTimeDeltaPartialTick(false));
        if (strength <= 0.0F) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        for (int band = 0; band < BANDS; band++) {
            float falloff = 1.0F - band / (float) BANDS;
            int color = Colors.withAlpha(0x8B0000, 0.28F * strength * falloff * falloff);
            int near = band * BAND_SIZE;
            int far = near + BAND_SIZE;
            graphics.fill(near, near, width - near, far, color);
            graphics.fill(near, height - far, width - near, height - near, color);
            graphics.fill(near, far, far, height - far, color);
            graphics.fill(width - far, far, width - near, height - far, color);
        }
    }
}
