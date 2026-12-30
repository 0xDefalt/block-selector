package io.github.defalt.blockselector.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OutlineSettingsTest {
    @Test
    void preservesStaticArgbAndAppliesGlowToAlphaAndWidth() {
        var settings = new OutlineSettings(0x80335577, -1, BlockSelectorColorMode.STATIC, 1, 2, 5);
        assertEquals(0xBC335577, OutlineColor.at(settings, 0));
        assertEquals(2.75F, settings.lineWidth());
    }

    @Test
    void gradientReachesBothColorsWithinOneCycle() {
        var settings = new OutlineSettings(0xFF000000, 0xFFFFFFFF, BlockSelectorColorMode.GRADIENT, 1, 2, 0);
        assertEquals(settings.primary(), OutlineColor.at(settings, 0));
        assertEquals(settings.secondary(), OutlineColor.at(settings, 0.5));
        assertEquals(settings.primary(), OutlineColor.at(settings, 1));
    }
}
