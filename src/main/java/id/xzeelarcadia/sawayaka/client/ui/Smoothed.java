/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

final class Smoothed {
    private final float speed;
    private float value;
    private float target;

    Smoothed(float initial, float speed) {
        this.value = initial;
        this.target = initial;
        this.speed = speed;
    }

    void aim(float next) {
        target = next;
    }

    void reset() {
        value = 0.0F;
        target = 0.0F;
    }

    float advance(float seconds) {
        value += (target - value) * (float) (1.0 - Math.exp(-speed * seconds));
        if (Math.abs(target - value) < 0.001F) {
            value = target;
        }
        return value;
    }

    float value() {
        return value;
    }

    float target() {
        return target;
    }
}