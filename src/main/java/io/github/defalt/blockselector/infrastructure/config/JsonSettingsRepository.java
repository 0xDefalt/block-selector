package io.github.defalt.blockselector.infrastructure.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import io.github.defalt.blockselector.application.SettingsRepository;
import io.github.defalt.blockselector.domain.OutlineSettings;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public final class JsonSettingsRepository implements SettingsRepository {
    public static final String FILE_NAME = "defalt-block-selector.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path path;

    public JsonSettingsRepository(Path path) {
        this.path = path.toAbsolutePath();
    }

    @Override
    public Optional<OutlineSettings> load() throws IOException {
        Path source = path;
        if (Files.notExists(source)) {
            for (String legacy : java.util.List.of("defalt-selector-outline.json", "defalt-outline-reforged.json", "outline-reforged.json")) {
                Path candidate = path.resolveSibling(legacy);
                if (Files.exists(candidate)) {
                    source = candidate;
                    break;
                }
            }
        }
        try (var reader = Files.newBufferedReader(source)) {
            var root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                throw new IOException("Expected a settings object in " + path);
            }
            var json = root.getAsJsonObject();
            var config = GSON.fromJson(json, BlockSelectorConfig.class);
            if (!json.has("colorMode") && json.has("rainbowEnabled") && json.get("rainbowEnabled").getAsBoolean()) {
                config.colorMode = "rainbow";
            }
            if (!json.has("animationCyclesPerSecond") && json.has("rainbowCyclesPerSecond")) {
                config.animationCyclesPerSecond = json.get("rainbowCyclesPerSecond").getAsFloat();
            }
            var settings = config.settings();
            if (!source.equals(path)) {
                save(settings);
            }
            return Optional.of(settings);
        } catch (NoSuchFileException exception) {
            return Optional.empty();
        } catch (JsonParseException | IllegalStateException | IllegalArgumentException | UnsupportedOperationException exception) {
            throw new IOException("Could not read settings from " + path, exception);
        }
    }

    @Override
    public void save(OutlineSettings settings) throws IOException {
        Path directory = Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(directory, FILE_NAME, ".tmp");
        try {
            Files.writeString(temporary, GSON.toJson(BlockSelectorConfig.from(settings)));
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
