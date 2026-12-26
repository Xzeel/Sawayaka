/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.particle.effects.GroundDecalParticle;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class SlimeTrailEffect implements EntityEffect {
    private static final int SLIME_COLOR = 0x76C15B;

    private final Map<Entity, Vec3> lastDecals = new WeakHashMap<>();

    @Override
    public void tick(EffectContext context, Entity entity) {
        var config = context.config();
        if (!config.slimeTrail || !entity.onGround() || !"minecraft:slime".equals(EntityIds.of(entity))) {
            return;
        }
        float width = entity.getBbWidth();
        double spacing = width * config.slimeTrailDensity.pick(70, 40, 22) / 100.0;
        Vec3 position = entity.position();
        Vec3 previous = lastDecals.get(entity);
        if (previous != null && previous.distanceToSqr(position) < spacing * spacing) {
            return;
        }
        lastDecals.put(entity, position);
        var spawner = context.spawner();
        double height = 0.005 + spawner.random().nextDouble() * 0.01;
        var particle = spawner.create(context.particles().slimeTrail, position.add(0.0, height, 0.0), Vec3.ZERO);
        if (particle instanceof GroundDecalParticle decal) {
            decal.resize(width * 0.62F);
            spawner.tint(decal, SLIME_COLOR);
        }
        int drops = config.slimeTrailDensity.pick(1, 3, 5);
        for (int count = 0; count < drops; count++) {
            Vec3 start = position.add(spawner.spread(width * 0.5), 0.08, spawner.spread(width * 0.5));
            Vec3 velocity = new Vec3(spawner.spread(0.05), 0.06 + spawner.random().nextDouble() * 0.08, spawner.spread(0.05));
            spawner.spawn(context.particles().slimeDrop, start, velocity, SLIME_COLOR);
        }
    }
}
