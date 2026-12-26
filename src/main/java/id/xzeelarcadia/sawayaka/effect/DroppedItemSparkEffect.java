/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

public final class DroppedItemSparkEffect implements EntityEffect {
    private static final int ITEMS_PER_DENSITY_STEP = 24;
    private static final int[] COLORS = {0xFFF4B8, 0xFFFFFF, 0x99F6E4};

    private long countedTick = -1;
    private int counted;
    private int crowd;

    @Override
    public void tick(EffectContext context, Entity entity) {
        if (!context.config().droppedItemSpark || !(entity instanceof ItemEntity)) {
            return;
        }
        if (context.time() != countedTick) {
            countedTick = context.time();
            crowd = counted;
            counted = 0;
        }
        counted++;
        int interval = context.config().droppedItemSparkIntensity.pick(14, 8, 4) * (1 + crowd / ITEMS_PER_DENSITY_STEP);
        if (!context.isDue(entity, interval)) {
            return;
        }
        var spawner = context.spawner();
        Vec3 position = entity.position().add(spawner.spread(0.28), 0.12 + spawner.random().nextDouble() * 0.45, spawner.spread(0.28));
        Vec3 velocity = new Vec3(spawner.spread(0.006), 0.008 + spawner.random().nextDouble() * 0.012, spawner.spread(0.006));
        spawner.spawn(context.particles().itemGlint, position, velocity, COLORS[spawner.random().nextInt(COLORS.length)]);
    }
}
