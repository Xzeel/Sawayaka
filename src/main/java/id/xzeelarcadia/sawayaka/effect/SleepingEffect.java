/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class SleepingEffect implements EntityEffect {
    @Override
    public void tick(EffectContext context, Entity entity) {
        boolean sleeper = entity instanceof Player || "minecraft:villager".equals(EntityIds.of(entity));
        if (!sleeper || !(entity instanceof LivingEntity living) || !living.isSleeping()) {
            return;
        }
        var config = context.config();
        var spawner = context.spawner();
        if (config.sleepingZParticles && context.isDue(entity, 18)) {
            Vec3 velocity = new Vec3(spawner.spread(0.006), 0.022, spawner.spread(0.006));
            spawner.spawn(context.particles().sleepZ, entity.position().add(0.0, 0.55, 0.0), velocity, 0xE0F2FE);
        }
        if (config.sleepingSnoreSound && context.isDue(entity, 70)) {
            SoundSource source = entity instanceof Player ? SoundSource.PLAYERS : SoundSource.NEUTRAL;
            context.sounds().play(context.level(), entity.position(), context.sounds().snore, source,
                    config.snoreVolume, 0.92F + spawner.random().nextFloat() * 0.16F);
        }
    }
}
