/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle.effects;

import id.xzeelarcadia.sawayaka.particle.ParticleCulling;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

public final class AmbientParticle extends SingleQuadParticle {
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float FADE_IN_TICKS = 2.0F;
    private static final float FADE_OUT_PORTION = 0.45F;
    private static final double PULL = 0.018;

    private final SpriteSet sprites;
    private final ParticleStyle style;
    private final ParticleCulling culling;
    private @Nullable Vec3 target;
    private float fade = 1.0F;
    private boolean occluded;

    public AmbientParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                           SpriteSet sprites, ParticleStyle style, ParticleCulling culling, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.sprites = sprites;
        this.style = style;
        this.culling = culling;
        xd = xSpeed;
        yd = ySpeed;
        zd = zSpeed;
        gravity = style.gravity();
        friction = style.friction();
        hasPhysics = style.collides();
        lifetime = style.minLifetime() + random.nextInt(style.maxLifetime() - style.minLifetime() + 1);
        quadSize = style.minSize() + random.nextFloat() * (style.maxSize() - style.minSize());
        if (style.animated()) {
            setSpriteFromAge(sprites);
        }
    }

    public void attractTo(Vec3 point) {
        target = point;
        hasPhysics = false;
    }

    @Override
    public void tick() {
        if (target != null) {
            pullTowards(target);
        }
        super.tick();
        if (!isAlive()) {
            return;
        }
        if (style.animated()) {
            setSpriteFromAge(sprites);
        }
        if (style.cullable() && (age & 7) == 1) {
            occluded = culling.isOccluded(level, x, y, z);
        }
    }

    @NullMarked
    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
        if (style.cullable() && culling.isEnabled() && (occluded || culling.isBeyondRange(camera.position(), x, y, z))) {
            return;
        }
        fade = FadeCurve.alpha(age + partialTicks, lifetime, FADE_IN_TICKS, FADE_OUT_PORTION);
        alpha = fade;
        super.extract(state, camera, partialTicks);
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return quadSize * (0.6F + 0.4F * fade);
    }

    @NullMarked
    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public int getLightCoords(float partialTick) {
        return style.glowing() ? FULL_BRIGHT : super.getLightCoords(partialTick);
    }

    private void pullTowards(Vec3 point) {
        double dx = point.x - x;
        double dy = point.y - y;
        double dz = point.z - z;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 0.18) {
            age = Math.max(age, lifetime - 5);
            return;
        }
        xd += dx / distance * PULL;
        yd += dy / distance * PULL;
        zd += dz / distance * PULL;
    }
}
