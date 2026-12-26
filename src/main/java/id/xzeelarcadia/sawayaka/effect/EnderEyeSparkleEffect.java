/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.particle.effects.AmbientParticle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class EnderEyeSparkleEffect implements EntityEffect {
    private static final int COLOR = 0x5EEAD4;

    @Override
    public void tick(EffectContext context, Entity entity) {
        var config = context.config();
        if (!config.portalSparkle || !config.enderEyeSparkle) {
            return;
        }
        if (entity instanceof Player player) {
            boolean mainHand = player.getMainHandItem().is(Items.ENDER_EYE);
            if ((mainHand || player.getOffhandItem().is(Items.ENDER_EYE)) && context.isDue(player, 7)) {
                emit(context, hand(player, mainHand), 0.35);
            }
        } else if ("minecraft:eye_of_ender".equals(EntityIds.of(entity)) && context.isDue(entity, 2)) {
            emit(context, entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0), 0.6);
        }
    }

    private Vec3 hand(Player player, boolean mainHand) {
        Vec3 look = player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double side = mainHand ? 0.35 : -0.35;
        return player.getEyePosition().add(look.scale(0.7)).add(right.scale(side)).add(0.0, -0.3, 0.0);
    }

    private void emit(EffectContext context, Vec3 center, double radius) {
        var spawner = context.spawner();
        Vec3 start = center.add(spawner.spread(radius), spawner.spread(radius), spawner.spread(radius));
        var particle = spawner.create(context.particles().portalGlint, start, Vec3.ZERO);
        if (particle instanceof AmbientParticle glint) {
            glint.attractTo(center);
            spawner.tint(glint, COLOR);
        }
    }
}
