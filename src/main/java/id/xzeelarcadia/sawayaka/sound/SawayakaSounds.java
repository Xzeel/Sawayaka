/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.sound;

import id.xzeelarcadia.sawayaka.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class SawayakaSounds {
    public final SoundEvent snore = register("snore");
    public final SoundEvent heartbeat = register("heartbeat");
    public final SoundEvent stomachGrowl = register("stomach_growl");
    public final SoundEvent sparkSoft = register("spark_soft");

    public final SoundEvent uiClick = register("ui_click");

    private final ConfigManager configs;

    public SawayakaSounds(ConfigManager configs) {
        this.configs = configs;
    }

    private static SoundEvent register(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("sawayaka", name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public void playClick() {
        float volume = (float) configs.config().uiClickVolume;
        if (volume > 0.0F) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(uiClick, 1.0F, volume));
        }
    }

    public void play(ClientLevel level, Vec3 position, SoundEvent event, SoundSource source, double volume, float pitch) {
        float scaled = (float) (volume * configs.config().masterVolume);
        if (scaled > 0.0F) {
            level.playLocalSound(position.x, position.y, position.z, event, source, scaled, pitch, false);
        }
    }
}
