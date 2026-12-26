/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka;

import com.mojang.blaze3d.platform.InputConstants;
import id.xzeelarcadia.sawayaka.client.render.LowHealthOverlay;
import id.xzeelarcadia.sawayaka.client.ui.SawayakaSettingsScreen;
import id.xzeelarcadia.sawayaka.client.ui.UiServices;
import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.effect.EffectManager;
import id.xzeelarcadia.sawayaka.effect.SmokeTextureHandler;
import id.xzeelarcadia.sawayaka.particle.ParticleCulling;
import id.xzeelarcadia.sawayaka.particle.ParticleRegistry;
import id.xzeelarcadia.sawayaka.particle.ParticleSpawner;
import id.xzeelarcadia.sawayaka.sound.SawayakaSounds;
import id.xzeelarcadia.sawayaka.util.Localizer;
import id.xzeelarcadia.sawayaka.util.Messages;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class SawayakaClient implements ClientModInitializer {
    private static @Nullable SawayakaClient instance;

    private final ConfigManager configs = new ConfigManager(
            FabricLoader.getInstance().getConfigDir().resolve("sawayaka.json"));
    private final SmokeTextureHandler smoke = new SmokeTextureHandler();
    private final Localizer localizer = new Localizer(configs);
    private final SawayakaSounds sounds = new SawayakaSounds(configs);
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        instance = this;
        configs.load();

        ParticleCulling culling = new ParticleCulling(configs);
        ParticleRegistry particles = new ParticleRegistry();
        particles.registerProviders(culling, configs);
        EffectManager effects = new EffectManager(configs, particles, new ParticleSpawner(culling), sounds);
        smoke.register();

        KeyMapping openSettings = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sawayaka.open_settings", InputConstants.KEY_O, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.consumeClick()) {
                openRequested = true;
            }
            if (openRequested) {
                openRequested = false;
                client.gui.setScreen(createSettingsScreen(client.gui.screen()));
            }
            effects.tick(client);
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(this::syncSmoke);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("sawayaka", "low_health_pulse"),
                new LowHealthOverlay(effects.heartbeat()));
        registerCommands();
    }

    public static @Nullable SawayakaClient instance() {
        return instance;
    }

    public Screen createSettingsScreen(@Nullable Screen parent) {
        UiServices services = new UiServices(configs, localizer, sounds, version(),
                () -> syncSmoke(Minecraft.getInstance()));
        return new SawayakaSettingsScreen(parent, services);
    }

    public Localizer localizer() {
        return localizer;
    }

    public String version() {
        return FabricLoader.getInstance().getModContainer("sawayaka")
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("1.1.0");
    }

    private void syncSmoke(Minecraft client) {
        smoke.sync(client, configs.config().updatedSmokeTextures);
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> dispatcher.register(
                ClientCommands.literal("sawayaka")
                        .executes(_ -> {
                            openRequested = true;
                            return 1;
                        })
                        .then(ClientCommands.literal("reload").executes(context -> {
                            boolean loaded = configs.load();
                            localizer.invalidate();
                            syncSmoke(context.getSource().getClient());
                            context.getSource().sendFeedback(Messages.prefixed(localizer.text(
                                    loaded ? "sawayaka.message.reloaded" : "sawayaka.message.reload_failed")));
                            return loaded ? 1 : 0;
                        }))));
    }
}
