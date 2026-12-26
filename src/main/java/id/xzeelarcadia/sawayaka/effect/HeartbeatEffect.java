/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public final class HeartbeatEffect implements PlayerEffect {
    private static final int PULSE_TICKS = 10;

    private int cooldown;
    private int pulse;
    private float severity;

    @Override
    public void tick(EffectContext context) {
        if (pulse > 0) {
            pulse--;
        }
        var config = context.config();
        var player = context.player();
        float threshold = config.lowHealthThresholdHearts * 2.0F;
        float health = player.getHealth();
        boolean active = (config.lowHealthHeartbeat || config.lowHealthPulse)
                && health > 0.0F && health <= threshold && !player.isCreative() && !player.isSpectator();
        if (!active) {
            cooldown = 0;
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        severity = Math.clamp(1.0F - (health - 1.0F) / threshold, 0.0F, 1.0F);
        cooldown = Math.round(Mth.lerp(severity, 24.0F, 12.0F));
        if (config.lowHealthPulse) {
            pulse = PULSE_TICKS;
        }
        if (config.lowHealthHeartbeat) {
            context.sounds().play(context.level(), player.position(), context.sounds().heartbeat, SoundSource.PLAYERS,
                    config.heartbeatVolume * Mth.lerp(severity, 0.5F, 1.0F), 1.0F);
        }
    }

    public float pulseStrength(float partialTick) {
        float remaining = Math.max(0.0F, pulse - partialTick) / PULSE_TICKS;
        return remaining * (0.5F + severity * 0.5F);
    }

    public void reset() {
        cooldown = 0;
        pulse = 0;
    }
}
