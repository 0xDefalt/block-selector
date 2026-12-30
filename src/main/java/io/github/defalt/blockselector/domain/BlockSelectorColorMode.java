package io.github.defalt.blockselector.domain;

import java.util.Locale;

public enum BlockSelectorColorMode {
    STATIC, RAINBOW, GRADIENT, PULSE, BREATHING;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static BlockSelectorColorMode fromId(String id) {
        for (var mode : values()) {
            if (mode.name().equalsIgnoreCase(id)) {
                return mode;
            }
        }
        return STATIC;
    }
}
