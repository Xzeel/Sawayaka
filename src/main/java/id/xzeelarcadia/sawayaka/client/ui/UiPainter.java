/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import id.xzeelarcadia.sawayaka.util.Colors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

record UiPainter(GuiGraphicsExtractor graphics, Font font, float alpha) {
    static final int ACCENT = 0x5EEAD4;
    static final int ACCENT_SOFT = 0x99F6E4;
    static final int TEXT = 0xF1F5F9;
    static final int MUTED = 0x9FB3C0;
    private static final float VISIBLE = 0.05F;

    void card(Area area, int radius, int rgb, float opacity) {
        int color = Colors.withAlpha(rgb, opacity * alpha);
        for (int row = 0; row < radius; row++) {
            int inset = inset(radius, row);
            graphics.fill(area.x() + inset, area.y() + row, area.right() - inset, area.y() + row + 1, color);
            graphics.fill(area.x() + inset, area.bottom() - row - 1, area.right() - inset, area.bottom() - row, color);
        }
        graphics.fill(area.x(), area.y() + radius, area.right(), area.bottom() - radius, color);
    }

    void outline(Area area, int radius, int rgb, float opacity) {
        int color = Colors.withAlpha(rgb, opacity * alpha);
        int previous = inset(radius, 0);
        graphics.fill(area.x() + previous, area.y(), area.right() - previous, area.y() + 1, color);
        graphics.fill(area.x() + previous, area.bottom() - 1, area.right() - previous, area.bottom(), color);
        for (int row = 1; row < radius; row++) {
            int inset = inset(radius, row);
            int end = Math.max(previous, inset + 1);
            int top = area.y() + row;
            int bottom = area.bottom() - row - 1;
            graphics.fill(area.x() + inset, top, area.x() + end, top + 1, color);
            graphics.fill(area.right() - end, top, area.right() - inset, top + 1, color);
            graphics.fill(area.x() + inset, bottom, area.x() + end, bottom + 1, color);
            graphics.fill(area.right() - end, bottom, area.right() - inset, bottom + 1, color);
            previous = inset;
        }
        graphics.fill(area.x(), area.y() + radius, area.x() + 1, area.bottom() - radius, color);
        graphics.fill(area.right() - 1, area.y() + radius, area.right(), area.bottom() - radius, color);
    }

    void text(Component label, int x, int y, int rgb) {
        if (alpha > VISIBLE) {
            graphics.text(font, label, x, y, Colors.withAlpha(rgb, alpha), false);
        }
    }

    void line(FormattedCharSequence line, int x, int y, int rgb) {
        if (alpha > VISIBLE) {
            graphics.text(font, line, x, y, Colors.withAlpha(rgb, alpha), false);
        }
    }

    void centered(Component label, Area area, int rgb) {
        int available = area.width() - 4;
        int labelWidth = font.width(label);
        float scale = labelWidth > available ? available / (float) labelWidth : 1.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(area.x() + area.width() / 2.0F, area.y() + area.height() / 2.0F);
        graphics.pose().scale(scale, scale);
        text(label, -labelWidth / 2, -4, rgb);
        graphics.pose().popMatrix();
    }

    void gradientTitle(String title, int x, int y) {
        int cursor = x;
        int length = title.codePointCount(0, title.length());
        int index = 0;
        for (int codePoint : title.codePoints().toArray()) {
            Component glyph = Component.literal(Character.toString(codePoint)).withStyle(ChatFormatting.BOLD);
            float ratio = length <= 1 ? 0.0F : index / (float) (length - 1);
            text(glyph, cursor, y, Colors.mix(ACCENT, 0x38BDF8, ratio));
            cursor += font.width(glyph);
            index++;
        }
    }

    private static int inset(int radius, int row) {
        double offset = radius - row - 0.5;
        return radius - (int) Math.round(Math.sqrt(radius * radius - offset * offset));
    }
}
