/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.ui;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import id.xzeelarcadia.sawayaka.config.Language;
import id.xzeelarcadia.sawayaka.config.SawayakaConfig;
import id.xzeelarcadia.sawayaka.util.Colors;
import id.xzeelarcadia.sawayaka.util.Easing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

public final class SawayakaSettingsScreen extends Screen {
    private static final long TRANSITION_NANOS = 200_000_000L;
    private static final long TAB_NANOS = 250_000_000L;
    private static final long PRESS_NANOS = 150_000_000L;
    private static final int LABEL_HEIGHT = 11;
    private static final int LINE_HEIGHT = 13;
    private static final int CONTROL_WIDTH = 92;
    private static final int CARD_GAP = 4;
    private static final String RESET_ID = "reset";
    private static final String DONE_ID = "done";

    private final @Nullable Screen parent;
    private final UiServices services;
    private final Map<String, Smoothed> animations = new HashMap<>();
    private final Smoothed scroll = new Smoothed(0.0F, 18.0F);
    private final List<Card> cards = new ArrayList<>();
    private @Nullable Language cardsLanguage;
    private SettingsTab tab = SettingsTab.GENERAL;
    private SettingsTab previousTab = SettingsTab.GENERAL;
    private @Nullable Drag drag;
    private String pressed = "";
    private long pressStart;
    private long tabStart;
    private long transitionStart;
    private long lastFrame;
    private float frameSeconds;
    private boolean closing;

    private record Card(SettingRow row, int offset, int height, List<FormattedCharSequence> label,
                        List<FormattedCharSequence> description) {
    }

    private record Drag(SettingRow.Slider slider, Area track, double ratio) {
        Drag moveTo(double x) {
            return new Drag(slider, track, Math.clamp((x - track.x()) / track.width(), 0.0, 1.0));
        }
    }

    public SawayakaSettingsScreen(@Nullable Screen parent, UiServices services) {
        super(services.localizer().text("sawayaka.screen.title"));
        this.parent = parent;
        this.services = services;
    }

    @Override
    protected void init() {
        if (transitionStart == 0L) {
            services.localizer().invalidate();
            transitionStart = System.nanoTime();
        }
        cardsLanguage = null;
    }

    @Override
    public void tick() {
        if (closing && System.nanoTime() - transitionStart >= TRANSITION_NANOS) {
            minecraft.gui.setScreen(parent);
        }
    }

    @Override
    public void onClose() {
        if (!closing) {
            closing = true;
            drag = null;
            transitionStart = System.nanoTime();
        }
    }

    @Override
    public void removed() {
        services.configs().save();
        services.onClosed().run();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @NullMarked
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) {
            super.extractBackground(graphics, mouseX, mouseY, delta);
            return;
        }
        float opacity = opacity();
        if (opacity > 0.35F) {
            graphics.blurBeforeThisStratum();
        }
        graphics.fill(0, 0, width, height, Colors.withAlpha(0x06141B, 0.3F * opacity));
    }

    @NullMarked
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        frameSeconds = lastFrame == 0L ? 0.0F : Math.min(0.1F, (now - lastFrame) / 1_000_000_000.0F);
        lastFrame = now;
        float opacity = opacity();
        float scale = 0.96F + 0.04F * (closing ? opacity : Easing.easeOutBack(elapsed(transitionStart, TRANSITION_NANOS), 1.2F));
        UiPainter painter = new UiPainter(graphics, font, opacity);
        PanelLayout layout = layout();
        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0F, height / 2.0F);
        graphics.pose().scale(scale, scale);
        graphics.pose().translate(-width / 2.0F, -height / 2.0F);
        paintPanel(painter, layout);
        paintTabs(painter, layout, mouseX, mouseY);
        paintCards(painter, layout.content(), mouseX, mouseY);
        paintButton(painter, RESET_ID, layout.reset(), text("sawayaka.button.reset"), mouseX, mouseY);
        paintButton(painter, DONE_ID, layout.done(), text("sawayaka.button.done"), mouseX, mouseY);
        graphics.pose().popMatrix();
    }

    @NullMarked
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (closing || event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        double x = event.x();
        double y = event.y();
        PanelLayout layout = layout();
        SettingsTab[] tabs = SettingsTab.values();
        for (int index = 0; index < tabs.length; index++) {
            if (layout.tab(index, tabs.length).contains(x, y)) {
                select(tabs[index]);
                return true;
            }
        }
        if (layout.done().contains(x, y)) {
            press(DONE_ID);
            onClose();
            return true;
        }
        if (layout.reset().contains(x, y)) {
            resetTab();
            press(RESET_ID);
            return true;
        }
        Area content = layout.content();
        if (!content.contains(x, y)) {
            return false;
        }
        for (Card card : cards(content)) {
            Area control = control(content, card);
            if (control.contains(x, y)) {
                return activate(card.row(), control, x);
            }
        }
        return false;
    }

    @NullMarked
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (drag == null) {
            return false;
        }
        drag = drag.moveTo(event.x());
        drag.slider().apply(config(), drag.ratio());
        return true;
    }

    @NullMarked
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (drag == null) {
            return false;
        }
        drag = null;
        services.configs().save();
        services.sounds().playClick();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        float limit = maxScroll(layout().content());
        scroll.aim(Math.clamp(scroll.target() - (float) scrollY * 28.0F, 0.0F, limit));
        return true;
    }

    private void select(SettingsTab next) {
        if (next != tab) {
            previousTab = tab;
            tab = next;
            tabStart = System.nanoTime();
            cardsLanguage = null;
            scroll.reset();
        }
        services.sounds().playClick();
    }

    private boolean activate(SettingRow row, Area control, double x) {
        SawayakaConfig config = config();
        switch (row) {
            case SettingRow.Toggle toggle -> toggle.setter().accept(config, !toggle.getter().test(config));
            case SettingRow.Choice choice -> choice.cycle().accept(config);
            case SettingRow.Slider slider -> {
                drag = new Drag(slider, control, 0.0).moveTo(x);
                slider.apply(config, drag.ratio());
                return true;
            }
            case SettingRow.Action action -> action.action().run();
            case SettingRow.Link link -> Blaze3D.openUri(link.uri());
            case SettingRow.Note _ -> {
                return false;
            }
        }
        services.configs().save();
        press(row.key());
        return true;
    }

    private void press(String id) {
        pressed = id;
        pressStart = System.nanoTime();
        services.sounds().playClick();
    }

    private void resetTab() {
        SawayakaConfig defaults = new SawayakaConfig();
        rows().forEach(row -> row.reset(config(), defaults));
        services.configs().save();
        cardsLanguage = null;
    }

    private void reload() {
        services.configs().load();
        services.localizer().invalidate();
        cardsLanguage = null;
        scroll.reset();
    }

    private SawayakaConfig config() {
        return services.configs().config();
    }

    private Component text(String key, Object... arguments) {
        return services.localizer().text(key, arguments);
    }

    private static float elapsed(long start, long duration) {
        return Math.clamp((System.nanoTime() - start) / (float) duration, 0.0F, 1.0F);
    }

    private float opacity() {
        float progress = elapsed(transitionStart, TRANSITION_NANOS);
        return closing ? 1.0F - Easing.easeInCubic(progress) : Easing.easeOutCubic(progress);
    }

    private PanelLayout layout() {
        return PanelLayout.of(width, height);
    }

    private List<SettingRow> rows() {
        return SettingsCatalog.rows(tab, services.version(), this::reload);
    }

    private List<Card> cards(Area content) {
        if (cardsLanguage == config().language) {
            return cards;
        }
        cards.clear();
        int offset = 0;
        for (SettingRow row : rows()) {
            boolean note = row instanceof SettingRow.Note;
            int textWidth = content.width() - 16 - (note ? 0 : CONTROL_WIDTH + 8);
            Object[] arguments = row instanceof SettingRow.Note filled ? filled.arguments().toArray() : new Object[0];
            List<FormattedCharSequence> label = font.split(text(row.labelKey(), arguments), textWidth);
            List<FormattedCharSequence> description = font.split(text(row.descriptionKey()), textWidth);
            int cardHeight = 11 + label.size() * LABEL_HEIGHT + description.size() * LINE_HEIGHT;
            cards.add(new Card(row, offset, cardHeight, label, description));
            offset += cardHeight + CARD_GAP;
        }
        cardsLanguage = config().language;
        return cards;
    }

    private float maxScroll(Area content) {
        List<Card> placed = cards(content);
        if (placed.isEmpty()) {
            return 0.0F;
        }
        Card last = placed.getLast();
        return Math.max(0, last.offset() + last.height() - content.height());
    }

    private int top(Area content, Card card) {
        return content.y() + card.offset() - Math.round(scroll.value());
    }

    private Area control(Area content, Card card) {
        return new Area(content.right() - CONTROL_WIDTH - 6, top(content, card) + 6, CONTROL_WIDTH, 16);
    }

    private void paintPanel(UiPainter painter, PanelLayout layout) {
        Area panel = new Area(layout.left(), layout.top(), layout.width(), layout.height());
        painter.card(panel, 8, 0x0F2027, 0.68F);
        painter.outline(panel, 8, 0xCCFBF1, 0.3F);
        painter.gradientTitle(text("sawayaka.screen.title").getString(), panel.x() + PanelLayout.PADDING, panel.y() + 8);
        Component version = Component.literal("v" + services.version());
        painter.text(version, panel.right() - PanelLayout.PADDING - font.width(version), panel.y() + 8, UiPainter.MUTED);
    }

    private void paintTabs(UiPainter painter, PanelLayout layout, int mouseX, int mouseY) {
        SettingsTab[] tabs = SettingsTab.values();
        float progress = elapsed(tabStart, TAB_NANOS);
        Area from = layout.tab(previousTab.ordinal(), tabs.length);
        Area to = layout.tab(tab.ordinal(), tabs.length);
        int indicatorX = Math.round(from.x() + (to.x() - from.x()) * Easing.easeOutBack(progress, 1.70158F));
        Area indicator = new Area(indicatorX + 1, to.y(), to.width() - 2, to.height() - 1);
        painter.card(indicator, 5, UiPainter.ACCENT, 0.2F);
        painter.outline(indicator, 5, UiPainter.ACCENT_SOFT, 0.55F);
        for (int index = 0; index < tabs.length; index++) {
            Area area = layout.tab(index, tabs.length);
            boolean selected = tabs[index] == tab;
            if (!selected && area.contains(mouseX, mouseY)) {
                painter.card(new Area(area.x() + 1, area.y(), area.width() - 2, area.height() - 1), 5, 0xFFFFFF, 0.07F);
            }
            int bounce = selected ? (int) Math.round(Math.sin(progress * Math.PI) * 2.0) : 0;
            painter.centered(text(tabs[index].titleKey()), new Area(area.x(), area.y() - bounce, area.width(), area.height()),
                    selected ? UiPainter.TEXT : UiPainter.MUTED);
        }
    }

    private void paintCards(UiPainter painter, Area content, int mouseX, int mouseY) {
        List<Card> placed = cards(content);
        float limit = maxScroll(content);
        if (scroll.target() > limit) {
            scroll.aim(limit);
        }
        scroll.advance(frameSeconds);
        painter.graphics().enableScissor(content.x(), content.y(), content.right(), content.bottom());
        for (Card card : placed) {
            Area bounds = new Area(content.x(), top(content, card), content.width(), card.height());
            if (bounds.bottom() < content.y() || bounds.y() > content.bottom()) {
                continue;
            }
            painter.card(bounds, 6, 0xFFFFFF, bounds.contains(mouseX, mouseY) ? 0.09F : 0.055F);
            painter.outline(bounds, 6, 0xCCFBF1, 0.12F);
            int lineY = bounds.y() + 6;
            for (FormattedCharSequence line : card.label()) {
                painter.line(line, bounds.x() + 8, lineY, UiPainter.TEXT);
                lineY += LABEL_HEIGHT;
            }
            lineY += 2;
            for (FormattedCharSequence line : card.description()) {
                painter.line(line, bounds.x() + 8, lineY, UiPainter.MUTED);
                lineY += LINE_HEIGHT;
            }
            paintControl(painter, card.row(), control(content, card), mouseX, mouseY);
        }
        painter.graphics().disableScissor();
    }

    private void paintControl(UiPainter painter, SettingRow row, Area area, int mouseX, int mouseY) {
        SawayakaConfig config = config();
        switch (row) {
            case SettingRow.Toggle toggle -> paintToggle(painter, toggle.key(), toggle.getter().test(config), area);
            case SettingRow.Slider slider -> paintSlider(painter, slider, area);
            case SettingRow.Choice choice -> paintButton(painter, choice.key(), area,
                    text(choice.valueKey().apply(config)), mouseX, mouseY);
            case SettingRow.Action action -> paintButton(painter, action.key(), area,
                    text(action.buttonKey()), mouseX, mouseY);
            case SettingRow.Link link -> paintButton(painter, link.key(), area, text(link.buttonKey()), mouseX, mouseY);
            case SettingRow.Note _ -> {
            }
        }
    }

    private void paintToggle(UiPainter painter, String id, boolean on, Area area) {
        Smoothed knob = animations.computeIfAbsent(id, _ -> new Smoothed(on ? 1.0F : 0.0F, 16.0F));
        knob.aim(on ? 1.0F : 0.0F);
        float position = knob.advance(frameSeconds);
        Area track = new Area(area.right() - 30, area.y() + 1, 30, 14);
        painter.card(track, 7, Colors.mix(0x475569, 0x14B8A6, position), 0.95F);
        Area handle = new Area(track.x() + 2 + Math.round(position * 16.0F), track.y() + 2, 10, 10);
        painter.card(handle, 5, 0xF8FAFC, 1.0F);
    }

    private void paintSlider(UiPainter painter, SettingRow.Slider slider, Area area) {
        SawayakaConfig config = config();
        boolean dragged = drag != null && drag.slider().key().equals(slider.key());
        float goal = (float) (dragged ? drag.ratio() : slider.ratio(config));
        Smoothed shown = animations.computeIfAbsent(slider.key(), _ -> new Smoothed(goal, 22.0F));
        shown.aim(goal);
        float ratio = shown.advance(frameSeconds);
        Area track = new Area(area.x(), area.bottom() - 4, area.width(), 4);
        painter.card(track, 2, 0x334155, 0.95F);
        painter.card(new Area(track.x(), track.y(), Math.max(4, Math.round(ratio * track.width())), 4), 2,
                UiPainter.ACCENT, 0.95F);
        int thumb = track.x() + Math.round(ratio * (track.width() - 8));
        painter.card(new Area(thumb, track.y() - 2, 8, 8), 4, 0xF8FAFC, 1.0F);
        Component value = Component.literal(slider.format(config));
        painter.text(value, area.right() - font.width(value), area.y(), UiPainter.TEXT);
    }

    private void paintButton(UiPainter painter, String id, Area area, Component label, int mouseX, int mouseY) {
        boolean hovered = area.contains(mouseX, mouseY);
        float press = id.equals(pressed) ? (float) Math.sin(elapsed(pressStart, PRESS_NANOS) * Math.PI) : 0.0F;
        float scale = 1.0F - 0.08F * press;
        var pose = painter.graphics().pose();
        pose.pushMatrix();
        pose.translate(area.x() + area.width() / 2.0F, area.y() + area.height() / 2.0F);
        pose.scale(scale, scale);
        pose.translate(-area.x() - area.width() / 2.0F, -area.y() - area.height() / 2.0F);
        painter.card(area, 6, hovered ? 0x14B8A6 : 0x334155, 0.9F);
        painter.outline(area, 6, UiPainter.ACCENT_SOFT, hovered ? 0.7F : 0.25F);
        painter.centered(label, area, UiPainter.TEXT);
        pose.popMatrix();
    }
}