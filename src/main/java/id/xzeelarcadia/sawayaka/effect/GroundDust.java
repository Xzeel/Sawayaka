/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.util.Colors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class GroundDust {
    private static final int NEUTRAL = 0xB8AD9E;

    private GroundDust() {
    }

    static void puff(EffectContext context, Entity entity, SimpleParticleType type, int amount, double speed) {
        BlockPos below = BlockPos.containing(entity.getX(), entity.getY() - 0.2, entity.getZ());
        BlockState state = context.blockState(below);
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return;
        }
        int mapColor = state.getMapColor(context.level(), below).col;
        int color = mapColor == 0 ? NEUTRAL : Colors.mix(mapColor, 0xFFFFFF, 0.25F);
        var spawner = context.spawner();
        double radius = entity.getBbWidth() * 0.5;
        for (int count = 0; count < amount; count++) {
            double angle = spawner.random().nextDouble() * Math.PI * 2.0;
            double distance = radius * (0.3 + spawner.random().nextDouble());
            double directionX = Math.cos(angle);
            double directionZ = Math.sin(angle);
            double push = speed * (0.4 + spawner.random().nextDouble() * 0.6);
            Vec3 position = entity.position().add(directionX * distance, 0.1, directionZ * distance);
            Vec3 velocity = new Vec3(directionX * push, 0.01 + spawner.random().nextDouble() * 0.03, directionZ * push);
            spawner.spawn(type, position, velocity, color);
        }
    }
}