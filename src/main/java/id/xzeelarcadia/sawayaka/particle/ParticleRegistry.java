/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle;

import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.particle.effects.AmbientParticle;
import id.xzeelarcadia.sawayaka.particle.effects.GroundDecalParticle;
import id.xzeelarcadia.sawayaka.particle.effects.ParticleStyle;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.LargeSmokeParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SmokeParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ParticleRegistry {
    public final SimpleParticleType spark = register("spark");
    public final SimpleParticleType sleepZ = register("sleep_z");
    public final SimpleParticleType slimeTrail = register("slime_trail");
    public final SimpleParticleType slimeDrop = register("slime_drop");
    public final SimpleParticleType mote = register("mote");
    public final SimpleParticleType magic = register("magic");
    public final SimpleParticleType fluff = register("fluff");
    public final SimpleParticleType emberFlame = register("ember_flame");
    public final SimpleParticleType emberSmoke = register("ember_smoke");
    public final SimpleParticleType dustCloud = register("dust_cloud");
    public final SimpleParticleType impactCloud = register("impact_cloud");
    public final SimpleParticleType portalGlint = register("portal_glint");
    public final SimpleParticleType itemGlint = register("item_glint");

    private static SimpleParticleType register(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath("sawayaka", name), FabricParticleTypes.simple(true));
    }

    public void registerProviders(ParticleCulling culling, ConfigManager configs) {
        ambient(spark, new ParticleStyle(14, 28, 0.025F, 0.05F, -0.04F, 0.94F, true, true, false, true), culling);
        ambient(sleepZ, new ParticleStyle(36, 46, 0.07F, 0.11F, -0.01F, 0.98F, true, false, false, true), culling);
        ambient(slimeDrop, new ParticleStyle(18, 32, 0.05F, 0.1F, 0.5F, 0.96F, false, true, false, true), culling);
        ambient(mote, new ParticleStyle(28, 48, 0.04F, 0.07F, 0.01F, 0.96F, true, false, false, true), culling);
        ambient(magic, new ParticleStyle(16, 28, 0.05F, 0.09F, 0.0F, 0.9F, true, false, true, true), culling);
        ambient(fluff, new ParticleStyle(34, 60, 0.06F, 0.11F, 0.12F, 0.9F, false, true, false, true), culling);
        ambient(emberFlame, new ParticleStyle(10, 18, 0.05F, 0.1F, -0.05F, 0.92F, true, false, true, true), culling);
        ambient(emberSmoke, new ParticleStyle(24, 40, 0.1F, 0.18F, -0.03F, 0.94F, false, false, true, true), culling);
        ambient(dustCloud, new ParticleStyle(16, 30, 0.16F, 0.3F, 0.02F, 0.86F, false, true, true, true), culling);
        ambient(impactCloud, new ParticleStyle(24, 44, 0.26F, 0.5F, 0.015F, 0.84F, false, true, true, true), culling);
        ambient(portalGlint, new ParticleStyle(24, 36, 0.045F, 0.085F, 0.0F, 0.88F, true, false, true, true), culling);
        ambient(itemGlint, new ParticleStyle(14, 26, 0.035F, 0.07F, -0.008F, 0.92F, true, false, true, true), culling);
        ParticleProviderRegistry.getInstance().register(slimeTrail,
                sprites -> (_, level, x, y, z, _, _, _, random) ->
                        new GroundDecalParticle(level, x, y, z, sprites, culling, random));

        ParticleStyle smoke = new ParticleStyle(18, 36, 0.09F, 0.16F, -0.02F, 0.95F, false, true, true, false);
        smokeOverride(ParticleTypes.SMOKE, SmokeParticle.Provider::new, smoke, culling, configs);
        ParticleStyle largeSmoke = new ParticleStyle(30, 56, 0.2F, 0.34F, -0.02F, 0.95F, false, true, true, false);
        smokeOverride(ParticleTypes.LARGE_SMOKE, LargeSmokeParticle.Provider::new, largeSmoke, culling, configs);
    }

    private static void ambient(SimpleParticleType type, ParticleStyle style, ParticleCulling culling) {
        ParticleProviderRegistry.getInstance().register(type,
                sprites -> (_, level, x, y, z, xSpeed, ySpeed, zSpeed, random) ->
                        new AmbientParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites, style, culling, random));
    }

    private static void smokeOverride(SimpleParticleType type,
                                      Function<SpriteSet, ParticleProvider<SimpleParticleType>> vanilla,
                                      ParticleStyle style, ParticleCulling culling, ConfigManager configs) {
        ParticleProviderRegistry.getInstance().register(type, sprites -> {
            ParticleProvider<SimpleParticleType> original = vanilla.apply(sprites);
            return (options, level, x, y, z, xSpeed, ySpeed, zSpeed, random) -> {
                if (!configs.config().updatedSmokeTextures) {
                    return original.createParticle(options, level, x, y, z, xSpeed, ySpeed, zSpeed, random);
                }
                AmbientParticle particle = new AmbientParticle(level, x, y, z,
                        xSpeed, ySpeed + 0.015 + random.nextDouble() * 0.02, zSpeed, sprites, style, culling, random);
                float shade = 0.16F + random.nextFloat() * 0.16F;
                particle.setColor(shade, shade, shade);
                return particle;
            };
        });
    }
}
