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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public final class DustEmissionEffect implements BlockEffect {
    private static final int GLOWSTONE_COLOR = 0xFFD86B;
    private static final int REDSTONE_COLOR = 0xFF2A1F;

    @Override
    public boolean accepts(SawayakaConfig config, BlockState state) {
        if (state.is(Blocks.GLOWSTONE)) {
            return config.glowstoneDust;
        }
        return config.redstoneDust && (state.is(Blocks.REDSTONE_BLOCK) || isActiveOre(state));
    }

    @Override
    public int interval(SawayakaConfig config) {
        return config.dustEmissionInterval;
    }

    @Override
    public void emit(EffectContext context, BlockPos pos, BlockState state) {
        var spawner = context.spawner();
        Direction face = Direction.getRandom(spawner.random());
        BlockPos neighbor = pos.relative(face);
        if (context.blockState(neighbor).isSolidRender()) {
            return;
        }
        Vec3 position = Vec3.atCenterOf(pos).add(
                face.getStepX() * 0.55 + (face.getStepX() == 0 ? spawner.spread(0.5) : 0.0),
                face.getStepY() * 0.55 + (face.getStepY() == 0 ? spawner.spread(0.5) : 0.0),
                face.getStepZ() * 0.55 + (face.getStepZ() == 0 ? spawner.spread(0.5) : 0.0));
        Vec3 velocity = new Vec3(face.getStepX() * 0.008, face.getStepY() * 0.008, face.getStepZ() * 0.008);
        int color = state.is(Blocks.GLOWSTONE) ? GLOWSTONE_COLOR : REDSTONE_COLOR;
        spawner.spawn(context.particles().mote, position, velocity, color);
    }

    private boolean isActiveOre(BlockState state) {
        boolean ore = state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE);
        return ore && state.getValue(BlockStateProperties.LIT);
    }
}