/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.phys.Vec3;

public final class SheepFluffEffect implements EntityEffect {
    private static final int SETTLE_TICKS = 20;

    private final Map<Entity, Boolean> shearedStates = new WeakHashMap<>();

    @Override
    public void tick(EffectContext context, Entity entity) {
        if (!(entity instanceof Sheep sheep)) {
            return;
        }
        boolean sheared = sheep.isSheared();
        Boolean previous = shearedStates.put(sheep, sheared);
        boolean justSheared = sheared && Boolean.FALSE.equals(previous) && sheep.tickCount > SETTLE_TICKS;
        if (!justSheared || !context.config().sheepFluff || sheep.isBaby()) {
            return;
        }
        var spawner = context.spawner();
        int color = sheep.getColor().getTextureDiffuseColor();
        int amount = context.config().sheepFluffAmount.pick(8, 18, 32);
        for (int count = 0; count < amount; count++) {
            Vec3 position = sheep.position().add(spawner.spread(0.45), 0.5 + spawner.random().nextDouble() * 0.6, spawner.spread(0.45));
            Vec3 velocity = new Vec3(spawner.spread(0.12), 0.06 + spawner.random().nextDouble() * 0.12, spawner.spread(0.12));
            spawner.spawn(context.particles().fluff, position, velocity, color);
        }
    }
}
