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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class LandingDustEffect implements EntityEffect {
    private static final int MAX_PARTICLES = 90;

    private final Map<Entity, Double> fallPeaks = new WeakHashMap<>();

    @Override
    public void tick(EffectContext context, Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (entity.isInWater() || entity.isPassenger() || isFlying(entity)) {
            fallPeaks.remove(entity);
            return;
        }
        if (!entity.onGround()) {
            fallPeaks.merge(entity, entity.getY(), Math::max);
            return;
        }
        Double peak = fallPeaks.remove(entity);
        var config = context.config();
        if (peak == null || !config.landingDustClouds) {
            return;
        }
        double fall = peak - entity.getY();
        if (fall >= config.landingDustMinFall) {
            double scale = config.landingDustIntensity.pick(60, 100, 130) / 100.0;
            int amount = (int) Math.clamp(fall * 8.0 * scale, 16.0 * scale, MAX_PARTICLES);
            double speed = Math.clamp(0.12 + fall * 0.015, 0.12, 0.35);
            GroundDust.puff(context, entity, context.particles().impactCloud, amount, speed);
        }
    }

    private boolean isFlying(Entity entity) {
        return entity instanceof Player player && (player.getAbilities().flying || player.isFallFlying());
    }
}
