/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import id.xzeelarcadia.sawayaka.config.Intensity;
import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

sealed interface SettingRow {
    String key();

    default String labelKey() {
        return "sawayaka.option." + key();
    }

    default String descriptionKey() {
        return labelKey() + ".description";
    }

    default void reset(SawayakaConfig config, SawayakaConfig defaults) {
    }

    record Toggle(String key, Predicate<SawayakaConfig> getter,
                  BiConsumer<SawayakaConfig, Boolean> setter) implements SettingRow {
        @Override
        public void reset(SawayakaConfig config, SawayakaConfig defaults) {
            setter.accept(config, getter.test(defaults));
        }
    }

    record Choice(String key, Function<SawayakaConfig, String> valueKey, Consumer<SawayakaConfig> cycle,
                  BiConsumer<SawayakaConfig, SawayakaConfig> restore) implements SettingRow {
        static Choice intensity(String key, Function<SawayakaConfig, Intensity> getter,
                                BiConsumer<SawayakaConfig, Intensity> setter) {
            return new Choice(key,
                    config -> "sawayaka.intensity." + getter.apply(config).name().toLowerCase(Locale.ROOT),
                    config -> setter.accept(config, getter.apply(config).next()),
                    (config, defaults) -> setter.accept(config, getter.apply(defaults)));
        }

        static Choice language() {
            return new Choice("language",
                    config -> "sawayaka.language." + config.language.name().toLowerCase(Locale.ROOT),
                    config -> config.language = config.language.next(),
                    (config, defaults) -> config.language = defaults.language);
        }

        @Override
        public void reset(SawayakaConfig config, SawayakaConfig defaults) {
            restore.accept(config, defaults);
        }
    }

    record Slider(String key, double min, double max, double step, boolean percent,
                  ToDoubleFunction<SawayakaConfig> getter,
                  ObjDoubleConsumer<SawayakaConfig> setter) implements SettingRow {
        static Slider of(String key, double min, double max, double step,
                         ToDoubleFunction<SawayakaConfig> getter, ObjDoubleConsumer<SawayakaConfig> setter) {
            return new Slider(key, min, max, step, false, getter, setter);
        }

        static Slider volume(String key, ToDoubleFunction<SawayakaConfig> getter,
                             ObjDoubleConsumer<SawayakaConfig> setter) {
            return new Slider(key, 0.0, 1.0, 0.05, true, getter, setter);
        }

        double ratio(SawayakaConfig config) {
            return Math.clamp((getter.applyAsDouble(config) - min) / (max - min), 0.0, 1.0);
        }

        void apply(SawayakaConfig config, double ratio) {
            double raw = min + Math.clamp(ratio, 0.0, 1.0) * (max - min);
            double snapped = Math.round(raw / step) * step;
            setter.accept(config, Math.clamp(snapped, min, max));
        }

        String format(SawayakaConfig config) {
            double value = getter.applyAsDouble(config);
            if (percent) {
                return Math.round(value * 100.0) + "%";
            }
            return step >= 1.0 ? Long.toString(Math.round(value)) : Double.toString(Math.round(value * 10.0) / 10.0);
        }

        @Override
        public void reset(SawayakaConfig config, SawayakaConfig defaults) {
            setter.accept(config, getter.applyAsDouble(defaults));
        }
    }

    record Note(String key, List<Object> arguments) implements SettingRow {
    }

    record Action(String key, String buttonKey, Runnable action) implements SettingRow {
    }

    record Link(String key, String buttonKey, URI uri) implements SettingRow {
    }
}
