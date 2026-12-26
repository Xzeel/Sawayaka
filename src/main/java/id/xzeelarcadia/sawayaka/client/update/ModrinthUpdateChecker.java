/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.update;

import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import id.xzeelarcadia.sawayaka.util.Localizer;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModrinthUpdateChecker implements UpdateChecker {
    private static final Logger LOGGER = LoggerFactory.getLogger("Sawayaka");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String slug;
    private final String currentVersion;
    private final Localizer localizer;

    public ModrinthUpdateChecker(String slug, String currentVersion, Localizer localizer) {
        this.slug = slug;
        this.currentVersion = currentVersion;
        this.localizer = localizer;
    }

    @NullMarked
    @Override
    public @Nullable UpdateInfo checkForUpdates() {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build()) {
            HttpRequest request = HttpRequest.newBuilder(endpoint())
                    .timeout(TIMEOUT)
                    .header("User-Agent", "Xzeel/Sawayaka/" + currentVersion)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                LOGGER.debug("Modrinth update check returned status {}", response.statusCode());
                return null;
            }
            UpdateChannel preference = UpdateChannel.getUserPreference();
            Release release = ReleaseSelector.newest(ReleaseSelector.parse(response.body()), currentVersion, allowed(preference));
            return release == null ? null : info(release);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return null;
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.debug("Modrinth update check failed", exception);
            return null;
        }
    }

    private URI endpoint() {
        String game = SharedConstants.getCurrentVersion().name();
        return URI.create("https://api.modrinth.com/v2/project/" + encode(slug) + "/version"
                + "?loaders=" + encode("[\"fabric\"]")
                + "&game_versions=" + encode("[\"" + game + "\"]")
                + "&include_changelog=false");
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static Set<String> allowed(UpdateChannel preference) {
        return switch (preference) {
            case RELEASE -> Set.of("release");
            case BETA -> Set.of("release", "beta");
            case ALPHA -> Set.of("release", "beta", "alpha");
        };
    }

    private UpdateInfo info(Release release) {
        String link = "https://modrinth.com/mod/" + slug + "/version/" + release.id();
        UpdateChannel channel = switch (release.channel()) {
            case "alpha" -> UpdateChannel.ALPHA;
            case "beta" -> UpdateChannel.BETA;
            default -> UpdateChannel.RELEASE;
        };
        return new ModrinthUpdateInfo(release.version(), link, channel, localizer);
    }

    private record ModrinthUpdateInfo(String version, String link, UpdateChannel channel,
                                      Localizer localizer) implements UpdateInfo {
        @Override
        public boolean isUpdateAvailable() {
            return true;
        }

        @NullMarked
        @Override
        public Component getUpdateMessage() {
            return localizer.text("sawayaka.update.install", version);
        }

        @NullMarked
        @Override
        public String getDownloadLink() {
            return link;
        }

        @NullMarked
        @Override
        public UpdateChannel getUpdateChannel() {
            return channel;
        }
    }
}