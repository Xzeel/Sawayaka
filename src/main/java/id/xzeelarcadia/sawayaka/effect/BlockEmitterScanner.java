/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BlockEmitterScanner {
    private static final int HORIZONTAL_RADIUS = 16;
    private static final int VERTICAL_RADIUS = 8;
    private static final int WIDTH = HORIZONTAL_RADIUS * 2 + 1;
    private static final int HEIGHT = VERTICAL_RADIUS * 2 + 1;
    private static final int VOLUME = WIDTH * WIDTH * HEIGHT;
    private static final int BLOCKS_PER_TICK = 1536;
    private static final int MAX_EMITTERS = 1024;
    private static final int MAX_EMISSIONS_PER_TICK = 48;

    private final List<BlockEffect> effects;
    private final Long2ObjectLinkedOpenHashMap<BlockEffect> emitters = new Long2ObjectLinkedOpenHashMap<>();
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private @Nullable ClientLevel scannedLevel;
    private BlockPos origin = BlockPos.ZERO;
    private int index;

    public BlockEmitterScanner(List<BlockEffect> effects) {
        this.effects = List.copyOf(effects);
    }

    public void tick(EffectContext context) {
        if (context.isElsewhere(scannedLevel)) {
            scannedLevel = context.level();
            emitters.clear();
            index = 0;
        }
        scan(context);
        emit(context);
    }

    private void scan(EffectContext context) {
        for (int step = 0; step < BLOCKS_PER_TICK; step++) {
            if (index == 0) {
                origin = context.player().blockPosition();
                prune();
            }
            int x = index % WIDTH - HORIZONTAL_RADIUS;
            int z = index / WIDTH % WIDTH - HORIZONTAL_RADIUS;
            int y = index / (WIDTH * WIDTH) - VERTICAL_RADIUS;
            cursor.setWithOffset(origin, x, y, z);
            BlockEffect match = find(context, context.blockState(cursor));
            if (match == null) {
                emitters.remove(cursor.asLong());
            } else if (emitters.size() < MAX_EMITTERS) {
                emitters.put(cursor.asLong(), match);
            }
            index = (index + 1) % VOLUME;
        }
    }

    private void prune() {
        emitters.keySet().removeIf((long key) -> {
            BlockPos pos = BlockPos.of(key);
            return Math.abs(pos.getX() - origin.getX()) > HORIZONTAL_RADIUS
                    || Math.abs(pos.getY() - origin.getY()) > VERTICAL_RADIUS
                    || Math.abs(pos.getZ() - origin.getZ()) > HORIZONTAL_RADIUS;
        });
    }

    private @Nullable BlockEffect find(EffectContext context, BlockState state) {
        if (state.isAir()) {
            return null;
        }
        for (BlockEffect effect : effects) {
            if (effect.accepts(context.config(), state)) {
                return effect;
            }
        }
        return null;
    }

    private void emit(EffectContext context) {
        int emitted = 0;
        for (var entry : emitters.long2ObjectEntrySet()) {
            long key = entry.getLongKey();
            BlockEffect effect = entry.getValue();
            int interval = effect.interval(context.config());
            if (Math.floorMod(context.time() + Long.hashCode(key * 0x9E3779B97F4A7C15L), (long) interval) != 0) {
                continue;
            }
            BlockPos pos = BlockPos.of(key);
            BlockState state = context.blockState(pos);
            if (effect.accepts(context.config(), state)) {
                effect.emit(context, pos, state);
                if (++emitted == MAX_EMISSIONS_PER_TICK) {
                    return;
                }
            }
        }
    }
}