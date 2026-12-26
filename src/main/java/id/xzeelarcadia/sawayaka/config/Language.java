/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.config;

import com.google.gson.annotations.SerializedName;

public enum Language {
    @SerializedName("en")
    ENGLISH("en_us"),
    @SerializedName("id")
    INDONESIAN("id_id");

    private final String code;
    Language(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public Language next() {
        return this == ENGLISH ? INDONESIAN : ENGLISH;
    }
}
