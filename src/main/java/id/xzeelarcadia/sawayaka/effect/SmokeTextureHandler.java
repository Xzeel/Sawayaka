/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.effect;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.LoggerFactory;

public final class SmokeTextureHandler {
    private static final Identifier PACK = Identifier.fromNamespaceAndPath("sawayaka", "updated_smoke");
    private static final int NAME_COLOR = 0x38BDF8;

    public void register() {
        boolean registered = FabricLoader.getInstance().getModContainer("sawayaka")
                .map(mod -> ResourceLoader.registerBuiltinPack(PACK, mod,
                        Component.literal("Sawayaka!").withStyle(style -> style.withColor(NAME_COLOR)),
                        PackActivationType.DEFAULT_ENABLED))
                .orElse(false);
        if (!registered) {
            LoggerFactory.getLogger("Sawayaka").warn("Built-in smoke pack could not be registered");
        }
    }

    public void sync(Minecraft client, boolean enabled) {
        var repository = client.getResourcePackRepository();
        String id = PACK.toString();
        boolean selected = repository.getSelectedIds().contains(id);
        if (selected == enabled) {
            return;
        }
        boolean changed = enabled ? repository.addPack(id) : repository.removePack(id);
        if (changed) {
            client.options.updateResourcePacks(repository);
        }
    }
}