/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.sounds.SoundSource;

public final class HungerGrowlEffect implements PlayerEffect {
    private static final int FIRST_DELAY_TICKS = 30;

    private int cooldown = FIRST_DELAY_TICKS;

    @Override
    public void tick(EffectContext context) {
        var config = context.config();
        var player = context.player();
        boolean hungry = config.lowHungerGrowl && player.getFoodData().getFoodLevel() <= config.lowHungerThreshold
                && player.isAlive() && !player.isCreative() && !player.isSpectator();
        if (!hungry) {
            cooldown = FIRST_DELAY_TICKS;
            return;
        }
        if (--cooldown > 0) {
            return;
        }
        var random = context.spawner().random();
        int spanSeconds = config.growlIntervalMaxSeconds - config.growlIntervalMinSeconds;
        cooldown = (config.growlIntervalMinSeconds + random.nextInt(spanSeconds + 1)) * 20;
        context.sounds().play(context.level(), player.position(), context.sounds().stomachGrowl, SoundSource.PLAYERS,
                config.growlVolume, 0.9F + random.nextFloat() * 0.2F);
    }
}
