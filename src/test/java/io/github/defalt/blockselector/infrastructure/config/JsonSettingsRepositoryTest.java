package io.github.defalt.blockselector.infrastructure.config;

import io.github.defalt.blockselector.domain.BlockSelectorColorMode;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class JsonSettingsRepositoryTest {
    @TempDir Path directory;

    @ParameterizedTest
    @ValueSource(strings = {"defalt-selector-outline.json", "defalt-outline-reforged.json", "outline-reforged.json"})
    void migratesLegacyColorsAndAnimation(String filename) throws IOException {
        Files.writeString(directory.resolve(filename), """
                {"outlineAlpha":64,"rainbowEnabled":true,"rainbowCyclesPerSecond":0.4}
                """);
        var repo = new JsonSettingsRepository(directory.resolve("defalt-block-selector.json"));
        var settings = repo.load().orElseThrow();
        assertEquals(BlockSelectorColorMode.RAINBOW, settings.mode());
        assertEquals(0.4F, settings.speed());
        assertEquals(0x40FFFFFF, settings.primary());
        assertTrue(Files.exists(directory.resolve("defalt-block-selector.json")));
        assertEquals(settings, repo.load().orElseThrow());
    }
}
