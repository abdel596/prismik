package com.abdel.prism.hud;

import com.abdel.prism.config.Config;
import com.abdel.prism.render.Colors;
import net.minecraft.client.gui.DrawContext;

/** Декоративные эффекты поверх экрана. */
public final class ScreenFx {
    private static final Config.Module FX_BARS = Config.screen("fx_bars", "Кино-полосы");
    private static final Config.Module FX_FRAME = Config.screen("fx_frame", "Цветная рамка");
    private static final Config.Module FX_TOPGLOW = Config.screen("fx_topglow", "Свечение сверху");
    private static final Config.Module FX_BOTTOMGLOW = Config.screen("fx_bottomglow", "Свечение снизу");
    private static final Config.Module FX_SIDES = Config.screen("fx_sides", "Боковое свечение");
    private static final Config.Module FX_SCAN = Config.screen("fx_scan", "Строки развёртки");
    private static final Config.Module FX_SWEEP = Config.screen("fx_sweep", "Бегущая линия");
    private static final Config.Module FX_RAINBOW = Config.screen("fx_rainbow", "Радужная полоса");
    private static final Config.Module FX_CORNERS = Config.screen("fx_corners", "Уголки экрана");
    private static final Config.Module FX_BUBBLES = Config.screen("fx_bubbles", "Пузыри на экране");
    private static final Config.Module FX_EMBERS = Config.screen("fx_embers", "Искры на экране");
    private static final Config.Module FX_RAIN = Config.screen("fx_rain", "Дождь на экране");
    private static final Config.Module FX_STARS = Config.screen("fx_stars", "Мерцающие звёзды");
    private static final Config.Module FX_EQUALIZER = Config.screen("fx_equalizer", "Эквалайзер");
    private static final Config.Module FX_PULSE = Config.screen("fx_pulse", "Пульс краёв");

    public static void init() {}

    private static int theme(float offset, float alpha) {
        return Colors.alpha(Colors.theme(offset), Math.max(0f, Math.min(1f, alpha)));
    }

    public static void render(DrawContext g, int w, int h) {
        long t = System.currentTimeMillis() % 1_000_000L;
        if (FX_BARS.enabled) { g.fill(0, 0, w, h / 10, 0xFF000000); g.fill(0, h - h / 10, w, h, 0xFF000000); }
        if (FX_FRAME.enabled) { for (int i = 0; i < 3; i++) g.drawBorder(i, i, w - i * 2, h - i * 2, theme(i * 0.1f, 0.8f - i * 0.25f)); }
        if (FX_TOPGLOW.enabled) { g.fillGradient(0, 0, w, h / 5, theme(0, 0.35f), theme(0, 0f)); }
        if (FX_BOTTOMGLOW.enabled) { g.fillGradient(0, h - h / 5, w, h, theme(0.3f, 0f), theme(0.3f, 0.35f)); }
        if (FX_SIDES.enabled) { for (int i = 0; i < 24; i++) { int c = theme(i * 0.01f, 0.3f * (1 - i / 24f)); g.fill(i * 2, 0, i * 2 + 2, h, c); g.fill(w - i * 2 - 2, 0, w - i * 2, h, c); } }
        if (FX_SCAN.enabled) { for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x30000000); }
        if (FX_SWEEP.enabled) { int y = (int) (t % 4000 * h / 4000); g.fillGradient(0, y - 18, w, y, theme(0, 0f), theme(0, 0.35f)); g.fill(0, y, w, y + 1, theme(0, 0.8f)); }
        if (FX_RAINBOW.enabled) { for (int x = 0; x < w; x += 4) g.fill(x, 0, x + 4, 2, theme(x / (float) w, 1f)); }
        if (FX_CORNERS.enabled) { int c = theme(0, 1f); for (int sx = 0; sx < 2; sx++) for (int sy = 0; sy < 2; sy++) { int x = sx == 0 ? 6 : w - 7, y = sy == 0 ? 6 : h - 7; g.fill(Math.min(x, x + (sx == 0 ? 24 : -23)), y, Math.max(x + 1, x + (sx == 0 ? 24 : -23)), y + 1, c); g.fill(x, Math.min(y, y + (sy == 0 ? 24 : -23)), x + 1, Math.max(y + 1, y + (sy == 0 ? 24 : -23)), c); } }
        if (FX_BUBBLES.enabled) { for (int i = 0; i < 24; i++) { int x = (i * 7919) % w; int y = h - (int) ((t / (18 + i % 7) + i * 101) % (h + 20)); int s = 3 + i % 5; g.drawBorder(x, y, s, s, theme(i * 0.04f, 0.6f)); } }
        if (FX_EMBERS.enabled) { for (int i = 0; i < 60; i++) { int x = (int) ((i * 6367 + Math.sin(t / 600.0 + i) * 12 + w) % w); int y = h - (int) ((t / (8 + i % 9) + i * 53) % (h / 2 + 1)); g.fill(x, y, x + 2, y + 2, theme(i * 0.015f, 0.7f)); } }
        if (FX_RAIN.enabled) { for (int i = 0; i < 90; i++) { int x = (i * 4513) % w; int y = (int) ((t / (2 + i % 3) + i * 149) % (h + 30)) - 20; g.fill(x, y, x + 1, y + 12, 0x60A0C8FF); } }
        if (FX_STARS.enabled) { for (int i = 0; i < 50; i++) { int x = (i * 9973) % w, y = (i * 3571) % (h / 2 + 1); float a = 0.4f + 0.4f * (float) Math.sin(t / 300.0 + i); g.fill(x - 1, y, x + 2, y + 1, theme(i * 0.02f, a)); g.fill(x, y - 1, x + 1, y + 2, theme(i * 0.02f, a)); } }
        if (FX_EQUALIZER.enabled) { for (int i = 0; i < w / 6; i++) { int bar = 3 + (int) (14 * Math.abs(Math.sin(t / 220.0 + i * 0.55) * Math.sin(t / 530.0 + i * 0.21))); g.fill(i * 6, h - bar, i * 6 + 4, h, theme(i * 0.01f, 0.55f)); } }
        if (FX_PULSE.enabled) { float a = 0.15f + 0.15f * (float) Math.sin(t / 450.0); g.fillGradient(0, 0, w, h / 6, theme(0, a), theme(0, 0f)); g.fillGradient(0, h - h / 6, w, h, theme(0, 0f), theme(0, a)); }
    }
}
