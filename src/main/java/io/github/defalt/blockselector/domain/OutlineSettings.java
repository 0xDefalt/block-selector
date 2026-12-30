package io.github.defalt.blockselector.domain;

public record OutlineSettings(int primary, int secondary, BlockSelectorColorMode mode, float speed, float thickness, int glow) {
    public static final OutlineSettings DEFAULTS = new OutlineSettings(-1, -1, BlockSelectorColorMode.STATIC, 0.10F, 2F, 0);

    public OutlineSettings {
        speed = Float.isFinite(speed) ? Math.clamp(speed, 0.01F, 10F) : 0.10F;
        thickness = Float.isFinite(thickness) ? Math.clamp(thickness, 0.5F, 16F) : 2F;
        glow = Math.clamp(glow, 0, 10);
    }

    public float lineWidth() {
        return thickness + glow * 0.15F;
    }
}
