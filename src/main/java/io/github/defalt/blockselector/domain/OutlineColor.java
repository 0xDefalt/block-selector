package io.github.defalt.blockselector.domain;

import java.awt.Color;

public final class OutlineColor {
    private OutlineColor() {
    }

    public static int at(OutlineSettings settings, double seconds) {
        int primary = settings.primary();
        int secondary = settings.secondary();
        float cycles = settings.speed();
        int color = switch (settings.mode()) {
            case RAINBOW -> resolveRainbowColor(primary, seconds, cycles);
            case GRADIENT -> lerpArgb(primary, secondary, triangleWave(seconds, cycles));
            case PULSE -> lerpArgb(primary, secondary, pulseBlend(seconds, cycles));
            case BREATHING -> resolveBreathingColor(primary, seconds, cycles);
            case STATIC -> primary;
        };
        int alpha = Math.min(255, (color >>> 24) + settings.glow() * 12);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static int resolveRainbowColor(int primaryArgb, double seconds, float cycles) {
        int alpha = (primaryArgb >>> 24) & 0xFF;
        float hue = fract(seconds * cycles);
        int rgb = Color.HSBtoRGB(hue, 1.0F, 1.0F) & 0x00FFFFFF;
        return (alpha << 24) | rgb;
    }

    private static int resolveBreathingColor(int primaryArgb, double seconds, float cycles) {
        float breathing = oscillation(seconds, cycles);
        float brightnessFactor = 0.55F + (breathing * 0.45F);
        float alphaFactor = 0.40F + (breathing * 0.60F);
        int alpha = Math.round(((primaryArgb >>> 24) & 0xFF) * alphaFactor);
        int rgb = scaleRgb(primaryArgb & 0x00FFFFFF, brightnessFactor);
        return (alpha << 24) | rgb;
    }

    private static float triangleWave(double seconds, float cycles) {
        float phase = fract(seconds * cycles);
        return phase < 0.5F ? phase * 2.0F : (1.0F - phase) * 2.0F;
    }

    private static float pulseBlend(double seconds, float cycles) {
        float pulse = oscillation(seconds, cycles);
        return pulse * pulse * pulse;
    }

    private static float oscillation(double seconds, float cycles) {
        double angle = seconds * cycles * Math.PI * 2.0;
        return 0.5F + (0.5F * (float) Math.sin(angle));
    }

    private static int scaleRgb(int rgb, float factor) {
        int red = Math.clamp(Math.round(((rgb >>> 16) & 0xFF) * factor), 0, 255);
        int green = Math.clamp(Math.round(((rgb >>> 8) & 0xFF) * factor), 0, 255);
        int blue = Math.clamp(Math.round((rgb & 0xFF) * factor), 0, 255);
        return (red << 16) | (green << 8) | blue;
    }

    private static int lerpArgb(int fromArgb, int toArgb, float factor) {
        float t = Math.clamp(factor, 0.0F, 1.0F);
        int alpha = lerp((fromArgb >>> 24) & 0xFF, (toArgb >>> 24) & 0xFF, t);
        int red = lerp((fromArgb >>> 16) & 0xFF, (toArgb >>> 16) & 0xFF, t);
        int green = lerp((fromArgb >>> 8) & 0xFF, (toArgb >>> 8) & 0xFF, t);
        int blue = lerp(fromArgb & 0xFF, toArgb & 0xFF, t);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int lerp(int from, int to, float factor) {
        return Math.round(from + ((to - from) * factor));
    }

    private static float fract(double value) {
        return (float) (value - Math.floor(value));
    }

}
