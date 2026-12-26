/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class BurningEntityEffect implements EntityEffect {
    @Override
    public void tick(EffectContext context, Entity entity) {
        var config = context.config();
        if (!config.burningEntityEffects || !(entity instanceof LivingEntity) || !entity.isOnFire() || !context.isDue(entity, 2)) {
            return;
        }
        var spawner = context.spawner();
        var particles = context.particles();
        boolean self = context.isFirstPersonSelf(entity);
        int amount = config.burningIntensity.pick(1, 2, 4);
        for (int count = 0; count < amount; count++) {
            Vec3 velocity = new Vec3(spawner.spread(0.02), 0.04 + spawner.random().nextDouble() * 0.05, spawner.spread(0.02));
            spawner.spawn(particles.spark, around(context, entity, self), velocity, 0xFF8A1F);
            if (!self) {
                spawner.spawn(particles.emberFlame, around(context, entity, false), new Vec3(0.0, 0.025, 0.0), 0xFFB347);
                if (spawner.random().nextInt(3) == 0) {
                    spawner.spawn(particles.emberSmoke, around(context, entity, false), new Vec3(0.0, 0.035, 0.0), 0x4B4B4B);
                }
            }
        }
    }

    private Vec3 around(EffectContext context, Entity entity, boolean low) {
        var spawner = context.spawner();
        double height = entity.getBbHeight() * (low ? 0.3 : 1.0);
        double radius = entity.getBbWidth() * 0.6;
        return entity.position().add(spawner.spread(radius), spawner.random().nextDouble() * height, spawner.spread(radius));
    }
}
