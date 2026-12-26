/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle;

import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ParticleCulling {
    private final ConfigManager configs;

    public ParticleCulling(ConfigManager configs) {
        this.configs = configs;
    }

    public boolean isBeyondRange(Vec3 camera, double x, double y, double z) {
        double limit = configs.config().particleRenderDistance;
        return camera.distanceToSqr(x, y, z) > limit * limit;
    }

    public boolean isOccluded(ClientLevel level, double x, double y, double z) {
        SawayakaConfig config = configs.config();
        Entity viewer = Minecraft.getInstance().getCameraEntity();
        if (viewer == null || !Objects.equals(viewer.level(), level) || !config.particleCulling || !config.particleOcclusionCulling) {
            return false;
        }
        ClipContext context = new ClipContext(viewer.getEyePosition(), new Vec3(x, y, z),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer);
        return level.clip(context).getType() == HitResult.Type.BLOCK;
    }

    public boolean isEnabled() {
        return configs.config().particleCulling;
    }
}