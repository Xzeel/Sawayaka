/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import id.xzeelarcadia.sawayaka.particle.ParticleRegistry;
import id.xzeelarcadia.sawayaka.particle.ParticleSpawner;
import id.xzeelarcadia.sawayaka.sound.SawayakaSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record EffectContext(
        Minecraft client,
        ClientLevel level,
        LocalPlayer player,
        SawayakaConfig config,
        ParticleRegistry particles,
        ParticleSpawner spawner,
        SawayakaSounds sounds,
        long time
) {
    public boolean isFirstPersonSelf(Entity entity) {
        return entity == player && client.options.getCameraType().isFirstPerson();
    }

    public BlockState blockState(BlockPos pos) {
        return level.getBlockState(pos);
    }

    public boolean isElsewhere(@Nullable ClientLevel other) {
        return other != level;
    }

    public boolean isDue(Entity entity, int interval) {
        return Math.floorMod(time + entity.getId(), (long) interval) == 0;
    }
}