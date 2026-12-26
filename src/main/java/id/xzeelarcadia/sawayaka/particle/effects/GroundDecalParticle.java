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
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NullMarked;

public final class GroundDecalParticle extends SingleQuadParticle {
    private final ParticleCulling culling;
    private final Quaternionf rotation;

    public GroundDecalParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites,
                               ParticleCulling culling, RandomSource random) {
        super(level, x, y, z, sprites.get(random));
        this.culling = culling;
        rotation = new Quaternionf()
                .rotateY((float) (random.nextInt(4) * Math.PI / 2.0))
                .rotateX((float) (-Math.PI / 2.0));
        hasPhysics = false;
        gravity = 0.0F;
        xd = 0.0;
        yd = 0.0;
        zd = 0.0;
        lifetime = 220 + random.nextInt(80);
        quadSize = 0.3F;
        alpha = 0.9F;
    }

    public void resize(float size) {
        quadSize = size;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (level.getBlockState(BlockPos.containing(x, y - 0.1, z)).isAir()) {
            lifetime = Math.min(lifetime, age + 12);
        }
    }

    @NullMarked
    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
        Vec3 view = camera.position();
        if (culling.isEnabled() && culling.isBeyondRange(view, x, y, z)) {
            return;
        }
        alpha = 0.9F * FadeCurve.alpha(age + partialTicks, lifetime, 3.0F, 0.4F);
        state.add(getLayer(),
                (float) (x - view.x), (float) (y - view.y), (float) (z - view.z),
                rotation.x, rotation.y, rotation.z, rotation.w,
                getQuadSize(partialTicks),
                getU0(), getU1(), getV0(), getV1(),
                ARGB.colorFromFloat(alpha, rCol, gCol, bCol),
                getLightCoords(partialTicks));
    }

    @NullMarked
    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }
}
