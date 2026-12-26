/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.jspecify.annotations.Nullable;

public final class MobHeadShaderEffect implements PlayerEffect {
    private static final Map<String, Identifier> SHADERS = Map.of(
            "minecraft:creeper_head", Identifier.withDefaultNamespace("creeper"),
            "supplementaries:enderman_head", Identifier.withDefaultNamespace("invert"));

    private @Nullable Identifier applied;

    @Override
    public void tick(EffectContext context) {
        Identifier wanted = context.config().mobHeadShaders ? wanted(context.client(), context.player()) : null;
        if (wanted == null) {
            release(context.client());
        } else {
            apply(context.client(), wanted);
        }
    }

    public void release(Minecraft client) {
        if (applied == null) {
            return;
        }
        if (applied.equals(client.gameRenderer.spectatedEntityPostEffect())) {
            client.gameRenderer.clearSpectatedEntityPostEffect();
        }
        applied = null;
    }

    private void apply(Minecraft client, Identifier wanted) {
        if (!wanted.equals(client.gameRenderer.spectatedEntityPostEffect())) {
            client.gameRenderer.setSpectatedEntityPostEffect(wanted);
            applied = wanted;
        }
    }

    private @Nullable Identifier wanted(Minecraft client, LocalPlayer player) {
        if (!client.options.getCameraType().isFirstPerson() || client.getCameraEntity() != player) {
            return null;
        }
        var head = player.getItemBySlot(EquipmentSlot.HEAD);
        return SHADERS.get(BuiltInRegistries.ITEM.getKey(head.getItem()).toString());
    }
}