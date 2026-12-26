/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.particle.ParticleRegistry;
import id.xzeelarcadia.sawayaka.particle.ParticleSpawner;
import id.xzeelarcadia.sawayaka.sound.SawayakaSounds;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class EffectManager {
    private final ConfigManager configs;
    private final ParticleRegistry particles;
    private final ParticleSpawner spawner;
    private final SawayakaSounds sounds;
    private final HeartbeatEffect heartbeat = new HeartbeatEffect();
    private final MobHeadShaderEffect mobHeadShader = new MobHeadShaderEffect();
    private final BlockEmitterScanner blocks = new BlockEmitterScanner(List.of(
            new FireSparksEffect(), new DustEmissionEffect(), new PortalSparkleEffect()));
    private final List<EntityEffect> entityEffects = List.of(
            new SleepingEffect(), new SlimeTrailEffect(), new MagicParticleEffect(), new SheepFluffEffect(),
            new BurningEntityEffect(), new RunningDustEffect(), new LandingDustEffect(), new EnderEyeSparkleEffect(),
            new DroppedItemSparkEffect());
    private final List<PlayerEffect> playerEffects = List.of(heartbeat, new HungerGrowlEffect(), mobHeadShader);
    private long time;

    public EffectManager(ConfigManager configs, ParticleRegistry particles, ParticleSpawner spawner, SawayakaSounds sounds) {
        this.configs = configs;
        this.particles = particles;
        this.spawner = spawner;
        this.sounds = sounds;
    }

    public HeartbeatEffect heartbeat() {
        return heartbeat;
    }

    public void tick(Minecraft client) {
        var level = client.level;
        var player = client.player;
        if (level == null || player == null) {
            heartbeat.reset();
            mobHeadShader.release(client);
            return;
        }
        if (client.isPaused()) {
            return;
        }
        var context = new EffectContext(client, level, player, configs.config(), particles, spawner, sounds, time++);
        playerEffects.forEach(effect -> effect.tick(context));
        blocks.tick(context);
        double range = configs.config().particleRenderDistance;
        for (Entity entity : level.entitiesForRendering()) {
            if (!entity.isInvisible() && entity.distanceToSqr(player) <= range * range) {
                for (EntityEffect effect : entityEffects) {
                    effect.tick(context, entity);
                }
            }
        }
    }
}
