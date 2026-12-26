/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class ReleaseSelectorTest {
    private static final Set<String> STABLE = Set.of("release");

    @Test
    void picksHighestAllowedVersion() {
        List<Release> releases = ReleaseSelector.parse("""
                [{"id":"a","version_number":"1.2.0","version_type":"release"},
                 {"id":"b","version_number":"1.10.0","version_type":"release"},
                 {"id":"c","version_number":"2.0.0","version_type":"beta"}]""");

        Release newest = ReleaseSelector.newest(releases, "1.1.0", STABLE);

        assertNotNull(newest);
        assertEquals("b", newest.id());
    }

    @Test
    void ignoresBuildMetadataAndCurrentVersion() {
        List<Release> releases = List.of(new Release("a", "v1.1.0+26.3", "release"));

        assertNull(ReleaseSelector.newest(releases, "1.1.0", STABLE));
    }

    @Test
    void ranksPreReleaseBelowRelease() {
        assertTrue(ReleaseSelector.compare("1.2.0-beta.1", "1.2.0") < 0);
    }

    @Test
    void returnsNothingForInvalidBody() {
        assertTrue(ReleaseSelector.parse("{not json").isEmpty());
        assertTrue(ReleaseSelector.parse("{\"error\":\"gone\"}").isEmpty());
    }
}
