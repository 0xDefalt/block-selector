package io.github.defalt.blockselector.client;

import io.github.defalt.blockselector.application.ManageSettings;
import io.github.defalt.blockselector.infrastructure.config.JsonSettingsRepository;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
import java.io.IOException;

public final class BlockSelectorClient implements ClientModInitializer {
    public static final ManageSettings SETTINGS = new ManageSettings(new JsonSettingsRepository(
            FabricLoader.getInstance().getConfigDir().resolve(JsonSettingsRepository.FILE_NAME)));

    @Override
    public void onInitializeClient() {
        try {
            SETTINGS.load();
        } catch (IOException exception) {
            LoggerFactory.getLogger("block-selector").warn("Could not load outline settings", exception);
        }
    }
}
