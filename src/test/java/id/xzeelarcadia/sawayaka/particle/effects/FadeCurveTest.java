/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.particle.effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class FadeCurveTest {
    @Test
    void startsAndEndsInvisible() {
        assertEquals(0.0F, FadeCurve.alpha(0.0F, 40, 3.0F, 0.4F), 1.0E-6F);
        assertEquals(0.0F, FadeCurve.alpha(40.0F, 40, 3.0F, 0.4F), 1.0E-6F);
    }

    @Test
    void decreasesGraduallyWhileFadingOut() {
        float previous = 1.0F;
        for (float age = 24.0F; age <= 40.0F; age += 0.5F) {
            float alpha = FadeCurve.alpha(age, 40, 3.0F, 0.4F);
            assertTrue(alpha <= previous && previous - alpha < 0.12F);
            previous = alpha;
        }
    }
}
