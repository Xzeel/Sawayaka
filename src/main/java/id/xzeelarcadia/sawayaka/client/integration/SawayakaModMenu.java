/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.UpdateChecker;
import id.xzeelarcadia.sawayaka.SawayakaClient;
import id.xzeelarcadia.sawayaka.client.update.ModrinthUpdateChecker;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.CustomValue;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

public final class SawayakaModMenu implements ModMenuApi {
    @NullMarked
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            SawayakaClient client = SawayakaClient.instance();
            return client == null ? parent : client.createSettingsScreen(parent);
        };
    }

    @Override
    public @Nullable UpdateChecker getUpdateChecker() {
        SawayakaClient client = SawayakaClient.instance();
        String slug = modrinthSlug();
        if (client == null || slug == null) {
            return null;
        }
        return new ModrinthUpdateChecker(slug, client.version(), client.localizer());
    }

    private @Nullable String modrinthSlug() {
        return FabricLoader.getInstance().getModContainer("sawayaka")
                .map(mod -> mod.getMetadata().getCustomValue("sawayaka"))
                .filter(value -> value.getType() == CustomValue.CvType.OBJECT)
                .map(value -> value.getAsObject().get("modrinth"))
                .filter(value -> value.getType() == CustomValue.CvType.STRING)
                .map(CustomValue::getAsString)
                .filter(slug -> !slug.isBlank())
                .orElse(null);
    }
}
