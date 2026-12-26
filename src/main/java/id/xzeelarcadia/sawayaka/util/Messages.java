/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class Messages {
    private static final String NAME = "Sawayaka";
    private static final int GRADIENT_FROM = 0x5EEAD4;
    private static final int GRADIENT_TO = 0x99F6E4;

    private Messages() {
    }

    public static Component prefixed(Component body) {
        MutableComponent message = Component.empty();
        for (int index = 0; index < NAME.length(); index++) {
            int color = Colors.mix(GRADIENT_FROM, GRADIENT_TO, index / (float) (NAME.length() - 1));
            message.append(Component.literal(String.valueOf(NAME.charAt(index)))
                    .withStyle(style -> style.withColor(color).withBold(true)));
        }
        message.append(Component.literal(" » ").withStyle(style -> style.withColor(0x64748B)));
        return message.append(body);
    }
}
