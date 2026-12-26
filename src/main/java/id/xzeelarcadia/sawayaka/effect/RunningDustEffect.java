/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;

public final class RunningDustEffect implements EntityEffect {
    private static final double PLAYER_SPEED = 0.15;
    private static final double MOB_SPEED = 0.17;
    private static final Set<String> RUNNERS = Set.of(
            "minecraft:zombie", "minecraft:husk", "minecraft:zombie_villager",
            "minecraft:skeleton", "minecraft:stray", "minecraft:bogged", "minecraft:villager");

    @Override
    public void tick(EffectContext context, Entity entity) {
        var config = context.config();
        if (!config.runningDustClouds || !context.isDue(entity, 3) || !entity.onGround()
                || entity.isInWater() || entity.isPassenger() || entity.isShiftKeyDown()) {
            return;
        }
        double speedX = entity.getX() - entity.xo;
        double speedZ = entity.getZ() - entity.zo;
        double speed = Math.sqrt(speedX * speedX + speedZ * speedZ);
        boolean running;
        if (entity instanceof Player player) {
            running = !player.isSpectator() && speed > PLAYER_SPEED && (!config.runningDustOnlySprint || player.isSprinting());
        } else {
            running = speed > MOB_SPEED && (entity instanceof Animal || RUNNERS.contains(EntityIds.of(entity)));
        }
        if (running) {
            GroundDust.puff(context, entity, context.particles().dustCloud, 3, 0.05);
        }
    }
}
