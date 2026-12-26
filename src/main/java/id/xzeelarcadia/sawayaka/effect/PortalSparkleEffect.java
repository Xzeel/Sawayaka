/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import id.xzeelarcadia.sawayaka.particle.effects.AmbientParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public final class PortalSparkleEffect implements BlockEffect {
    private static final int[] NETHER_COLORS = {0xC084FC, 0xE879F9, 0xA78BFA};
    private static final int[] END_COLORS = {0x5EEAD4, 0xA7F3D0, 0xC4B5FD};

    @Override
    public boolean accepts(SawayakaConfig config, BlockState state) {
        if (!config.portalSparkle) {
            return false;
        }
        if (state.is(Blocks.NETHER_PORTAL)) {
            return config.netherPortalSparkle;
        }
        return config.endPortalSparkle && (state.is(Blocks.END_PORTAL) || isFilledFrame(state));
    }

    @Override
    public int interval(SawayakaConfig config) {
        return 8;
    }

    @Override
    public void emit(EffectContext context, BlockPos pos, BlockState state) {
        if (context.spawner().random().nextBoolean()) {
            return;
        }
        if (state.is(Blocks.NETHER_PORTAL)) {
            nether(context, pos, state);
        } else if (state.is(Blocks.END_PORTAL)) {
            end(context, pos);
        } else {
            frame(context, pos, state);
        }
    }

    private void nether(EffectContext context, BlockPos pos, BlockState state) {
        var spawner = context.spawner();
        boolean spansX = state.getValue(BlockStateProperties.HORIZONTAL_AXIS) == Direction.Axis.X;
        double depth = (spawner.random().nextBoolean() ? 1.0 : -1.0) * (0.7 + spawner.random().nextDouble() * 0.7);
        double lateral = spawner.spread(0.7);
        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 start = center.add(spansX ? lateral : depth, spawner.spread(0.7), spansX ? depth : lateral);
        double drift = spawner.spread(0.3);
        Vec3 target = center.add(spansX ? drift : 0.0, spawner.spread(0.3), spansX ? 0.0 : drift);
        glint(context, start, target, NETHER_COLORS);
    }

    private void end(EffectContext context, BlockPos pos) {
        var spawner = context.spawner();
        Vec3 base = Vec3.atBottomCenterOf(pos);
        Vec3 start = base.add(spawner.spread(0.9), 1.5 + spawner.random().nextDouble() * 0.9, spawner.spread(0.9));
        glint(context, start, base.add(spawner.spread(0.3), 0.65, spawner.spread(0.3)), END_COLORS);
    }

    private void frame(EffectContext context, BlockPos pos, BlockState state) {
        var spawner = context.spawner();
        Direction inward = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        Vec3 base = Vec3.atBottomCenterOf(pos);
        Vec3 start = base.add(spawner.spread(0.35), 1.05 + spawner.random().nextDouble() * 0.3, spawner.spread(0.35));
        Vec3 target = base.add(inward.getStepX() * 2.0, 0.75, inward.getStepZ() * 2.0);
        glint(context, start, target, END_COLORS);
    }

    private void glint(EffectContext context, Vec3 start, Vec3 target, int[] colors) {
        var spawner = context.spawner();
        var particle = spawner.create(context.particles().portalGlint, start, Vec3.ZERO);
        if (particle instanceof AmbientParticle glint) {
            glint.attractTo(target);
            spawner.tint(glint, colors[spawner.random().nextInt(colors.length)]);
        }
    }

    private boolean isFilledFrame(BlockState state) {
        return state.is(Blocks.END_PORTAL_FRAME) && state.getValue(EndPortalFrameBlock.HAS_EYE);
    }
}
