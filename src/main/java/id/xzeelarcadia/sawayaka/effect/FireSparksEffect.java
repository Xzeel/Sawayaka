/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public final class FireSparksEffect implements BlockEffect {
    private static final int[] FIRE_COLORS = {0xFFD800, 0xFF8A1F, 0xFF6A00};
    private static final int[] SOUL_COLORS = {0x60F5FA, 0x2FD3DB, 0x01A7AC};

    @Override
    public boolean accepts(SawayakaConfig config, BlockState state) {
        if (state.is(Blocks.LAVA)) {
            return config.lavaSparks;
        }
        return config.fireSparks && (isOpenFlame(state) || isTorch(state) || isLitCampfireOrCandle(state));
    }

    @Override
    public int interval(SawayakaConfig config) {
        return config.fireSparksIntensity.pick(18, 9, 4);
    }

    @Override
    public void emit(EffectContext context, BlockPos pos, BlockState state) {
        var spawner = context.spawner();
        var random = spawner.random();
        if (state.is(Blocks.LAVA)) {
            if (context.blockState(pos.above()).isAir() && random.nextInt(6) == 0) {
                spark(context, new Vec3(pos.getX() + random.nextDouble(), pos.getY() + 1.0, pos.getZ() + random.nextDouble()),
                        FIRE_COLORS, 0.08);
            }
            return;
        }
        boolean soul = state.is(Blocks.SOUL_FIRE) || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH)
                || state.is(Blocks.SOUL_CAMPFIRE);
        Vec3 source = source(context, pos, state);
        spark(context, source, soul ? SOUL_COLORS : FIRE_COLORS, isTorch(state) ? 0.025 : 0.05);
        boolean crackles = state.getBlock() instanceof CampfireBlock || state.getBlock() instanceof BaseFireBlock;
        if (crackles && random.nextInt(14) == 0) {
            context.sounds().play(context.level(), source, context.sounds().sparkSoft, SoundSource.BLOCKS,
                    context.config().sparkVolume, 0.85F + random.nextFloat() * 0.3F);
        }
    }

    private void spark(EffectContext context, Vec3 position, int[] colors, double speed) {
        var spawner = context.spawner();
        Vec3 velocity = new Vec3(spawner.spread(speed * 0.5), speed * (0.4 + spawner.random().nextDouble()), spawner.spread(speed * 0.5));
        spawner.spawn(context.particles().spark, position, velocity, colors[spawner.random().nextInt(colors.length)]);
    }

    private Vec3 source(EffectContext context, BlockPos pos, BlockState state) {
        var spawner = context.spawner();
        Vec3 base = Vec3.atBottomCenterOf(pos);
        if (state.is(Blocks.WALL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return base.add(facing.getStepX() * -0.27, 0.92, facing.getStepZ() * -0.27);
        }
        if (isTorch(state)) {
            return base.add(0.0, 0.7, 0.0);
        }
        if (state.getBlock() instanceof AbstractCandleBlock) {
            return base.add(spawner.spread(0.15), 0.55, spawner.spread(0.15));
        }
        return base.add(spawner.spread(0.35), 0.45, spawner.spread(0.35));
    }

    private boolean isOpenFlame(BlockState state) {
        return state.getBlock() instanceof BaseFireBlock;
    }

    private boolean isTorch(BlockState state) {
        return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH);
    }

    private boolean isLitCampfireOrCandle(BlockState state) {
        boolean candidate = state.getBlock() instanceof CampfireBlock || state.getBlock() instanceof AbstractCandleBlock;
        return candidate && state.getValue(BlockStateProperties.LIT);
    }
}