/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class MagicParticleEffect implements EntityEffect {
    private static final int[] ALLAY_COLORS = {0x7DE3FF, 0xA5F3FC, 0x60C8FF};
    private static final int[] VEX_COLORS = {0x8B7BA8, 0x5B4B7A, 0x3F7F86};

    @Override
    public void tick(EffectContext context, Entity entity) {
        var config = context.config();
        String id = EntityIds.of(entity);
        if (config.allayMagic && "minecraft:allay".equals(id) && context.isDue(entity, 4)) {
            emit(context, entity, ALLAY_COLORS, 0.008);
        } else if (config.vexMagic && "minecraft:vex".equals(id) && context.isDue(entity, 3)) {
            emit(context, entity, VEX_COLORS, 0.03);
        }
    }

    private void emit(EffectContext context, Entity entity, int[] colors, double speed) {
        var spawner = context.spawner();
        Vec3 position = entity.position().add(spawner.spread(0.35), 0.1 + spawner.random().nextDouble() * entity.getBbHeight(),
                spawner.spread(0.35));
        Vec3 velocity = new Vec3(spawner.spread(speed), spawner.spread(speed), spawner.spread(speed));
        spawner.spawn(context.particles().magic, position, velocity, colors[spawner.random().nextInt(colors.length)]);
    }
}
