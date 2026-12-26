/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ParticleSpawner {
    private final ParticleCulling culling;
    private final RandomSource random = RandomSource.create();

    public ParticleSpawner(ParticleCulling culling) {
        this.culling = culling;
    }

    public RandomSource random() {
        return random;
    }

    public double spread(double radius) {
        return (random.nextDouble() - 0.5) * 2.0 * radius;
    }

    public void spawn(SimpleParticleType type, Vec3 position, Vec3 velocity, int rgb) {
        tint(create(type, position, velocity), rgb);
    }

    public @Nullable Particle create(SimpleParticleType type, Vec3 position, Vec3 velocity) {
        Minecraft client = Minecraft.getInstance();
        Vec3 viewer = client.gameRenderer.mainCamera().position();
        if (culling.isBeyondRange(viewer, position.x, position.y, position.z) || isThrottled(client.options.particles().get())) {
            return null;
        }
        return client.particleEngine.createParticle(type, position.x, position.y, position.z,
                velocity.x, velocity.y, velocity.z);
    }

    public void tint(@Nullable Particle particle, int rgb) {
        if (particle instanceof SingleQuadParticle quad) {
            quad.setColor((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
        }
    }

    private boolean isThrottled(ParticleStatus status) {
        return switch (status) {
            case ALL -> false;
            case DECREASED -> random.nextBoolean();
            case MINIMAL -> random.nextInt(4) != 0;
        };
    }
}
